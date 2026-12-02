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

@file:OptIn(ExperimentalSerializationApi::class)

package com.sandrabot.sandra.constants

import com.sandrabot.sandra.exceptions.MissingContentException
import com.sandrabot.sandra.utils.flatten
import com.sandrabot.sandra.utils.useResourceStream
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromStream
import net.dv8tion.jda.api.interactions.DiscordLocale

/**
 * This class is used to load, store, and access all the content strings for use throughout the bot.
 */
object ContentStore {

    private val contentMap: Map<DiscordLocale, Map<String, Any>>

    /**
     * Locales that are currently available for use.
     */
    val locales: Set<DiscordLocale>

    init {
        val dataMap = mutableMapOf<DiscordLocale, MutableMap<String, Any>>()
        for (locale in AvailableContent.entries) {
            // parse the content file by streaming it and flattening the paths
            val content = useResourceStream("content/${locale.commonName}.json") {
                Json.decodeFromStream<JsonObject>(this).flatten()
            }
            // use the metadata to reliably select the appropriate locale
            val discordLocale = DiscordLocale.from(content["meta.locale"] as String)
            // prevent metadata from being entered into the content map
            dataMap.getOrPut(discordLocale) { mutableMapOf() }.putAll(content.filterKeys { !it.startsWith("meta") })
        }
        // prevent runtime modifications to the content map
        contentMap = dataMap.toMap()
        locales = contentMap.keys
    }

    /**
     * Retrieve the content at the specified [path] with the preferred [locale].
     *
     * * If the [locale] is unavailable, the default locale will be used instead (en-US).
     * * If the content contains a list, a random entry from the list will be chosen.
     *
     * @return The content at [path].
     *
     * @throws MissingContentException No content exists at this path.
     *
     * @see getList
     */
    operator fun get(locale: DiscordLocale, path: String): String {
        return when (val content = getAny(locale, path)) {
            is String -> content
            is List<*> -> content.random() as String
            else -> throw AssertionError("Illegal type for content path $locale/$path = $content")
        }
    }

    /**
     * Allows you to retrieve the entire list of possible values at the specified [path].
     *
     * @throws IllegalArgumentException The content at this path is not a list.
     * @throws MissingContentException No content exists at this path.
     *
     * @see get
     */
    fun getList(locale: DiscordLocale, path: String): List<String> {
        return when (val content = getAny(locale, path)) {
            is List<*> -> content.filterIsInstance<String>()
            else -> throw IllegalArgumentException("Content path $locale/$path is not a list")
        }
    }

    private fun getAny(locale: DiscordLocale, path: String): Any {
        val targetLocale = if (locale in contentMap) locale else DiscordLocale.ENGLISH_US
        val targetMap = contentMap[targetLocale] ?: throw AssertionError("Missing default content map")
        return targetMap[path] ?: throw MissingContentException(targetLocale, path)
    }

}
