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

package com.sandrabot.sandra.entities

import com.sandrabot.sandra.constants.ContentStore
import net.dv8tion.jda.api.entities.Guild
import net.dv8tion.jda.api.interactions.DiscordLocale

/**
 * Utility class for conveniently handling content and keeping context between translations.
 */
class LocaleContext(val locale: DiscordLocale, val root: String? = null) {

    // this value is used often, we can save it instead of recreating it every time
    private val javaLocale = locale.toLocale()

    constructor(guild: Guild?, locale: DiscordLocale, root: String? = null) : this(
        when {
            guild == null -> locale
            locale != guild.locale -> locale
            else -> guild.locale
        }, root
    )

    /**
     * Creates a new context with the specified [newRoot] appended to the existing [root].
     * Useful for creating sub-contexts.
     *
     * @return A new [LocaleContext] instance with the updated root.
     */
    fun withRoot(newRoot: String) = LocaleContext(locale, append(newRoot))

    /**
     * Retrieve content using the [root] and [path], then format it using [args] and the [locale].
     *
     * @see getAny
     */
    operator fun get(path: String, vararg args: Any?) = ContentStore[locale, append(path)].format(javaLocale, *args)

    /**
     * Retrieve and format any string template at [path], without using the root.
     *
     * @see get
     */
    fun getAny(path: String, vararg args: Any?) = ContentStore[locale, path].format(javaLocale, *args)

    private fun append(path: String): String = if (root.isNullOrEmpty()) path else "$root.$path"

}
