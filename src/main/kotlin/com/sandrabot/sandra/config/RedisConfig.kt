/*
 * Copyright 2026 Avery Carroll, Logan Devecka, and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.sandrabot.sandra.config

import kotlinx.serialization.Serializable

/**
 * Object used to configure database connections within the Redis manager.
 */
@Serializable
data class RedisConfig(

    /**
     * Hostname of the Redis server location.
     * **(Default: localhost)**
     */
    val host: String = "localhost",

    /**
     * User used to authenticate with the Redis server. Optional.
     * **(Default: default)**
     */
    val user: String = "default",

    /**
     * Password used to authenticate with the Redis server. Optional.
     * **(Default: null)**
     */
    val password: String? = null,

    /**
     * Port that the Redis server is listening on.
     * **(Default: 6379)**
     */
    val port: Int = 6379,

    /**
     * Database number to use for the Redis connection.
     * **(Default: 0)**
     */
    val database: Int = 0,

)
