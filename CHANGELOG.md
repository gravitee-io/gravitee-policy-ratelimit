## [5.0.5](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/5.0.4...5.0.5) (2026-12-03)


### Bug Fixes

* **ratelimit:** release the async lock when a waiting request is dropped ([c57f28f](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/c57f28fe121b179edd376c501ce8a52930445b6e))

## [5.0.4](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/5.0.3...5.0.4) (2026-10-26)


### Bug Fixes

* **ratelimit:** bound async flush concurrency ([79200a3](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/79200a3adc98953ea72e981e4e0031aa3c8ed6e0))

## [5.0.3](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/5.0.2...5.0.3) (2026-10-07)


### Bug Fixes

* **deps:** stop packaging libraries provided by the APIM runtime ([f56d093](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/f56d0938cb9e0fd19f032467c1f57e87007d29cb))

## [5.0.2](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/5.0.1...5.0.2) (2026-08-17)


### Bug Fixes

* prevent 500s when rate-limit, quota and spike-arrest are saved without a limit ([#153](https://github.com/gravitee-io/gravitee-policy-ratelimit/issues/153)) ([02c5ee6](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/02c5ee68b10f96d63154b93ffa710d5fc63dcef3))

## [5.0.1](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/5.0.0...5.0.1) (2026-07-03)


### Bug Fixes

* **ratelimit:** reuse static Completable on success path ([13d7462](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/13d746252f164284e8c698fff773fa0e0ca17bef))

# [5.0.0](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/4.3.0...5.0.0) (2026-06-24)


### Bug Fixes

* **deps:** update gravitee-apim.version to 4.12.0-milestone.6 ([7192f4d](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/7192f4dfef5ccac20d379108e6b2b56c4a2d71f2))


### Features

* **ratelimit-service:** async repository and service ([d614869](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/d6148697c4716360e1b42985151fb9ffb5e1067c))
* **ratelimit:** tunable async flush interval ([560c4d3](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/560c4d3febd8af5c6b81e24afabb9da0db67ac32))
* **token-bucket:** add token-bucket-rate-limit policy ([576f48f](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/576f48fe54b44473e8e34849fcc089de3fb0d348))
* **token-bucket:** async (non-strict) mode flag ([ff704ca](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/ff704caa49fa9afc366a30833769555fbc7e4cb2))
* **token-bucket:** support v4 message APIs ([5d41d06](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/5d41d068a107fb45807f1257d96daee37d5f1592))


### BREAKING CHANGES

* **token-bucket:** now requires APIM 4.12.0+ (token-bucket SPI)

# [4.3.0](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/4.2.1...4.3.0) (2026-02-23)


### Features

* enable A2A Proxy support ([7661482](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/766148226e213c9cf7451b8704879d88220c305f))

## [4.2.1](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/4.2.0...4.2.1) (2026-02-13)


### Bug Fixes

* provide minimum value for periodTime in quota and rate-limit policies ([1f6bb5f](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/1f6bb5fbde65fccf3d39e829c8aaaa12ffdc0da5))

# [4.2.0](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/4.1.1...4.2.0) (2025-12-11)


### Bug Fixes

* freeze time unit with dynamic duration ([2d1d8b3](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/2d1d8b3c9843940ef326a4427fe70baa9540000d))
* update readme ([e32e4cf](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/e32e4cfb2f04efcc9cedf806cb2fe630a2cd08ac))


### Features

* add the mcp & llm proxies to the policies ([b7e3bc5](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/b7e3bc51a29b04990590e0653e31a92de8e95c84))
* time duration expression in quota policy ([5faf3df](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/5faf3df52bfc84e2ff905e5eb81ed1479c6829f5))
* time duration expression in rate limit policy ([53f1fec](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/53f1fec97182356a7776d83db07007fa877d4b19))
* time duration expression in spike arrest policy ([ebeac77](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/ebeac7759082c3029bcb2ab501629ef5f195848f))

# [4.2.0-alpha.2](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/4.2.0-alpha.1...4.2.0-alpha.2) (2025-11-18)


### Bug Fixes

* freeze time unit with dynamic duration ([19f1c03](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/19f1c033d0ebb33e950d1ca884a74bd848a92b65))
* update readme ([24f7b3e](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/24f7b3efcf378f10ff333d27a81c731014829d45))


### Features

* time duration expression in quota policy ([89ab00a](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/89ab00a115b268c4fd2870065651dfebea111efb))
* time duration expression in rate limit policy ([faf00a3](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/faf00a3ee0fffd164e8b2f08d0352579d3751e50))
* time duration expression in spike arrest policy ([638142f](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/638142fc43e5fb46a6dbc3050190315df588e962))

# [4.2.0-alpha.1](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/4.1.1...4.2.0-alpha.1) (2025-11-13)


### Features

* add the mcp & llm proxies to the policies ([e821ae6](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/e821ae668a580e4ac88dd4544d2a388e328f2239))

## [4.1.1](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/4.1.0...4.1.1) (2025-10-13)


### Bug Fixes

* improve documentation of behaviour of async mode ([03021f9](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/03021f9727a07fbeb4be513a2e4b663637fa23d1))

# [4.1.0](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/4.0.1...4.1.0) (2025-10-02)


### Features

* add new options to control behaviour in case of redis error ([33aef7c](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/33aef7cddba4f086b8cb2d20c828fd9e8193ce04))
* implement new params in quota quota policy ([2cd0050](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/2cd0050959c751bf39463518ab63cc2deba0ddf4))
* implement params in spike arrest policy ([fb7877c](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/fb7877c76e555e49463a58764aab1ac40fa7ae19))

## [4.0.1](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/4.0.0...4.0.1) (2025-09-18)


### Bug Fixes

* update apim to 4.9.0-alpha.2 ([9d7a4be](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/9d7a4bef776b6aaf3a9d569f95a2c8ccfa18ca5a))

# [4.0.0](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/3.0.0...4.0.0) (2025-09-17)


### Features

* include cause throwable in the execution failure ([b49c918](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/b49c9185743bd18b281252e9669c6646a467ff12))


### BREAKING CHANGES

* requires APIM version 4.9.0 or later

# [3.0.0](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/2.1.3...3.0.0) (2025-04-15)


* feat!: allow use spike arrest on V4 message APIs ([44840df](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/44840dff1a0e4b25527523f91bbc09f3e854970f))
* feat!: allow use rate limit on V4 message APIs ([468334d](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/468334dc522b706f81e6a1abd90d2a387bf45e33))
* feat!: allow use quota on V4 message APIs ([7a5ac9a](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/7a5ac9adef185aefea217ceb003cc69e4ea031a8))


### Features

* create library to shared code between policies ([6960c5c](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/6960c5c69f034ab5695e5664badc54a6b755e25e))


### BREAKING CHANGES

* use HttpPolicy break compatibility with APIM v4.5 and below

APIM-9188
* use HttpPolicy break compatibility with APIM v4.5 and below

APIM-9188
* use HttpPolicy break compatibility with APIM v4.5 and below

APIM-9188

## [2.1.3](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/2.1.2...2.1.3) (2024-10-09)


### Bug Fixes

* avoid deadlock when exception was thrown by ([50bc691](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/50bc691bbb2c56bdcc1464d33af9a67e3e14cb91))

## [2.1.2](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/2.1.1...2.1.2) (2024-06-24)


### Bug Fixes

* update language used in the HTTP response ([7018194](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/7018194597ba60bc25b7e48256dbecde4fc6d7d7))

## [2.1.1](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/2.1.0...2.1.1) (2024-04-30)


### Bug Fixes

* use async vertx lock mechanism ([46f732b](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/46f732b43236cc81dce35ec4aef6990b3c63ea83))

# [2.1.0](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/2.0.2...2.1.0) (2024-02-29)


### Features

* add an option to ignore host IP and subscription detail ([ba5d3ee](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/ba5d3ee6349c9fce9ad15f82ac7f0bc4a95adfba))

## [2.0.2](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/2.0.1...2.0.2) (2023-07-20)


### Bug Fixes

* update policy description ([52855b9](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/52855b9e978192eaef5e98e374775390832874fb))

## [2.0.1](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/2.0.0...2.0.1) (2023-04-11)


### Bug Fixes

* clean schema-form to make them compatible with gio-form-json-schema component ([3e1ae23](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/3e1ae23b5f70f2f663259e6cee4d5b033761a71c))

# [2.0.0](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/1.15.0...2.0.0) (2022-12-09)


### chore

* bump to rxJava3 ([0641730](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/064173010225c118982d2805e0a7377a6f46ca13))


### BREAKING CHANGES

* rxJava3 required

# [2.0.0-alpha.1](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/1.15.0...2.0.0-alpha.1) (2022-10-19)


### chore

* bump to rxJava3 ([0641730](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/064173010225c118982d2805e0a7377a6f46ca13))


### BREAKING CHANGES

* rxJava3 required

# [1.15.0](https://github.com/gravitee-io/gravitee-policy-ratelimit/compare/1.14.0...1.15.0) (2022-01-21)


### Features

* **headers:** Internal rework and introduce HTTP Headers API ([b96b14a](https://github.com/gravitee-io/gravitee-policy-ratelimit/commit/b96b14ad3a64848cd7d8e94742331d65317a6862)), closes [gravitee-io/issues#6772](https://github.com/gravitee-io/issues/issues/6772)
