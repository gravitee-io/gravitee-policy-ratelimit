/*
 * Copyright © 2015 The Gravitee team (http://gravitee.io)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.gravitee.gateway.services.ratelimit;

import io.gravitee.repository.ratelimit.api.RateLimitRepository;
import io.gravitee.repository.ratelimit.model.RateLimit;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.disposables.Disposable;
import io.vertx.rxjava3.core.Vertx;
import io.vertx.rxjava3.core.shareddata.Lock;
import io.vertx.rxjava3.core.shareddata.SharedData;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import lombok.CustomLog;
import lombok.Setter;

/**
 * @author David BRASSELY (david.brassely at graviteesource.com)
 * @author GraviteeSource Team
 */
@Setter
@CustomLog
public class AsyncRateLimitRepository implements RateLimitRepository<RateLimit> {

    private static final Long LOCK_TIMEOUT_MILLIS = 250L;

    /** Default reconcile interval, preserved from the original hardcoded value. */
    public static final long DEFAULT_FLUSH_INTERVAL_MILLIS = 5000L;

    /**
     * Keys reconciled at once by this flusher. Each command's timeout covers one round-trip plus the serial
     * script time of the in-flight batch, so timeout safety holds around this default. Both async flushers
     * share the Redis connection with strict-mode traffic.
     */
    public static final int DEFAULT_FLUSH_CONCURRENCY = 16;

    /**
     * Ceiling for one flusher so both flushers (256) stay under the 1024 waiting-handler limit.
     * This bounds the queue only. A value near the ceiling can still time out the tail of the batch;
     * timeout safety is {@link #DEFAULT_FLUSH_CONCURRENCY}, not this ceiling.
     */
    public static final int MAX_FLUSH_CONCURRENCY = 128;

    private final Set<String> keys = new CopyOnWriteArraySet<>();
    private final SharedData sharedData;
    private LocalRateLimitRepository localCacheRateLimitRepository;
    private RateLimitRepository<RateLimit> remoteCacheRateLimitRepository;
    private Disposable mergeSubscription;

    /** How often the local counters are reconciled to the store (ms). Configured globally via the gateway service. */
    private long flushIntervalMillis = DEFAULT_FLUSH_INTERVAL_MILLIS;

    /** Maximum number of keys reconciled to the store at the same time. Configured globally via the gateway service. */
    private int flushConcurrency = DEFAULT_FLUSH_CONCURRENCY;

    public AsyncRateLimitRepository(final Vertx vertx) {
        this.sharedData = vertx.sharedData();
    }

    public void setFlushIntervalMillis(long flushIntervalMillis) {
        this.flushIntervalMillis = flushIntervalMillis > 0 ? flushIntervalMillis : DEFAULT_FLUSH_INTERVAL_MILLIS;
    }

    public void setFlushConcurrency(int flushConcurrency) {
        if (flushConcurrency <= 0) {
            this.flushConcurrency = DEFAULT_FLUSH_CONCURRENCY;
            return;
        }
        this.flushConcurrency = Math.min(flushConcurrency, MAX_FLUSH_CONCURRENCY);
    }

    public void initialize() {
        mergeSubscription = Flowable.<Long, Long>generate(
            () -> 0L,
            (state, emitter) -> {
                emitter.onNext(state);
                return state + 1;
            }
        )
            .delay(flushIntervalMillis, TimeUnit.MILLISECONDS)
            .rebatchRequests(1)
            .filter(interval -> !keys.isEmpty())
            .concatMapCompletable(interval -> Flowable.fromIterable(keys).flatMapCompletable(this::flushKey, false, flushConcurrency))
            .onErrorComplete()
            .subscribe();
    }

    private Completable flushKey(String key) {
        return sharedData
            .getLocalLock(key)
            .flatMapCompletable(lock ->
                localCacheRateLimitRepository
                    .get(key)
                    // Remote rate is incremented by the local counter value
                    // If the remote does not contain existing value, use the local counter
                    .flatMapSingle(localRateLimit ->
                        remoteCacheRateLimitRepository
                            .incrementAndGet(key, localRateLimit.getLocal(), () -> localRateLimit)
                            .map(rateLimit -> {
                                // Set the counter with the latest value from the repository
                                localRateLimit.setCounter(rateLimit.getCounter());

                                // Re-init the local counter
                                localRateLimit.setLocal(0L);

                                return localRateLimit;
                            })
                            .flatMap(rateLimit -> localCacheRateLimitRepository.save(rateLimit))
                    )
                    .doFinally(lock::release)
                    // And save the new counter value into the local cache
                    .doOnSuccess(localRateLimit -> keys.remove(key))
                    .ignoreElement()
            )
            // Covers lock acquisition too. An error here must not complete the interval stream.
            .doOnError(throwable ->
                log.error("An unexpected error occurs while refreshing asynchronous rate-limit for key '{}'", key, throwable)
            )
            .onErrorComplete();
    }

    public void clean() {
        if (mergeSubscription != null) {
            mergeSubscription.dispose();
        }
    }

    @Override
    public Single<RateLimit> incrementAndGet(String key, long weight, Supplier<RateLimit> supplier) {
        Single<Lock> lockAcquisition = sharedData.getLocalLockWithTimeout(key, LOCK_TIMEOUT_MILLIS);
        return lockAcquisition
            // A request dropped while queued for the lock can still be granted it. The acquisition is cached, so
            // subscribing again reuses that grant instead of queueing a new one, and releases it.
            .doOnDispose(() -> lockAcquisition.subscribe(Lock::release, ignored -> {}))
            .flatMap(lock ->
                Single.defer(() ->
                    localCacheRateLimitRepository
                        .incrementAndGet(key, weight, () -> new LocalRateLimit(supplier.get()))
                        .doOnSuccess(localRateLimit -> keys.add(localRateLimit.getKey()))
                ).doFinally(lock::release)
            );
    }
}
