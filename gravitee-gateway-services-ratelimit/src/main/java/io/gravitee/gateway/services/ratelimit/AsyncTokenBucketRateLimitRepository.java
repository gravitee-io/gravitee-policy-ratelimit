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

import io.gravitee.repository.ratelimit.api.TokenBucketConsumeResult;
import io.gravitee.repository.ratelimit.api.TokenBucketRateLimitRepository;
import io.gravitee.repository.ratelimit.model.TokenBucket;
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
 * Non-strict token-bucket repository. Every request refills and consumes against a node-local bucket
 * ({@link LocalTokenBucketRateLimitRepository}) with no store round-trip; a scheduler periodically
 * reconciles each touched key's locally-consumed delta to the backing store. The token-bucket
 * analogue of {@code AsyncRateLimitRepository}.
 */
@Setter
@CustomLog
public class AsyncTokenBucketRateLimitRepository implements TokenBucketRateLimitRepository<TokenBucket> {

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
    private LocalTokenBucketRateLimitRepository localCacheTokenBucketRepository;
    private TokenBucketRateLimitRepository<TokenBucket> remoteCacheTokenBucketRepository;
    private Disposable mergeSubscription;

    /** How often the local deltas are reconciled to the store (ms). Configured globally via the gateway service. */
    private long flushIntervalMillis = DEFAULT_FLUSH_INTERVAL_MILLIS;

    /** Maximum number of keys reconciled to the store at the same time. Configured globally via the gateway service. */
    private int flushConcurrency = DEFAULT_FLUSH_CONCURRENCY;

    public AsyncTokenBucketRateLimitRepository(final Vertx vertx) {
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

    @Override
    public Single<TokenBucketConsumeResult> refillAndTryConsume(
        String key,
        long tokensRequested,
        long refillRate,
        long refillPeriodMillis,
        long capacity,
        long nowMillis,
        Supplier<TokenBucket> supplier
    ) {
        Single<Lock> lockAcquisition = sharedData.getLocalLockWithTimeout(key, LOCK_TIMEOUT_MILLIS);
        return lockAcquisition
            // A request dropped while queued for the lock can still be granted it. The acquisition is cached, so
            // subscribing again reuses that grant instead of queueing a new one, and releases it.
            .doOnDispose(() -> lockAcquisition.subscribe(Lock::release, ignored -> {}))
            .flatMap(lock ->
                Single.defer(() ->
                    localCacheTokenBucketRepository
                        .refillAndTryConsume(key, tokensRequested, refillRate, refillPeriodMillis, capacity, nowMillis, () ->
                            new LocalTokenBucket(supplier.get())
                        )
                        .doOnSuccess(result -> keys.add(key))
                ).doFinally(lock::release)
            );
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

    /**
     * Push the node's locally-consumed delta to the store as a single batched consume, then re-anchor the
     * local bucket from the store's verdict. The local view stays approximate between reconciles (other
     * nodes consume too), which is the non-strict trade-off.
     *
     * <p>The batched consume is all-or-nothing: if the store has fewer tokens than the delta it debits
     * nothing and returns {@code allowed=false}. That outcome means the global bucket is depleted — the
     * cluster has hit the limit — so this node is treated as out of tokens and throttles back to its local
     * refill rate, rather than re-arming to the store's still-positive remaining and over-serving again.
     * The over-served delta cannot be un-served; it is dropped (a bounded, one-time overshoot) rather than
     * carried forward, which would balloon the debt under sustained overload.
     */
    private Single<LocalTokenBucket> reconcile(LocalTokenBucket local) {
        long now = System.currentTimeMillis();
        Single<TokenBucketConsumeResult> remoteCall = remoteCacheTokenBucketRepository.refillAndTryConsume(
            local.getKey(),
            local.getLocalConsumed(),
            local.getRefillRate(),
            local.getRefillPeriodMillis(),
            local.getCapacity(),
            now,
            // Seed the store with a PLAIN TokenBucket, never the LocalTokenBucket subclass: a distributed
            // store (e.g. Hazelcast) serialises the seed across the cluster, and the gateway-services class
            // is not on the store plugin's classloader (ClassNotFoundException). The store only needs the
            // key + subscription, which the copy carries.
            () -> new TokenBucket(local)
        );

        // A null Single means rate limiting is disabled (no-op store): nothing to reconcile, just clear the delta.
        if (remoteCall == null) {
            local.setLocalConsumed(0L);
            return localCacheTokenBucketRepository.save(local);
        }

        return remoteCall
            .map(result -> {
                // allowed: the store accepted the batch; adopt its authoritative remaining.
                // rejected: the store is depleted; throttle this node (0 tokens) so it does not over-serve again.
                local.setTokens(result.allowed() ? result.remainingTokens() : 0L);
                local.setLastRefillTime(now);
                local.setLocalConsumed(0L);
                return local;
            })
            .flatMap(localCacheTokenBucketRepository::save);
    }

    private Completable flushKey(String key) {
        return sharedData
            .getLocalLock(key)
            .flatMapCompletable(lock ->
                localCacheTokenBucketRepository
                    .get(key)
                    .flatMapSingle(this::reconcile)
                    .doFinally(lock::release)
                    .doOnSuccess(local -> keys.remove(key))
                    .ignoreElement()
            )
            // Covers lock acquisition too, so one failure cannot stop the interval stream.
            // The key is removed only on success, so a transient store error is retried next cycle.
            .doOnError(throwable -> log.error("Failed to reconcile asynchronous token-bucket for key '{}'", key, throwable))
            .onErrorComplete();
    }

    public void clean() {
        if (mergeSubscription != null) {
            mergeSubscription.dispose();
        }
    }
}
