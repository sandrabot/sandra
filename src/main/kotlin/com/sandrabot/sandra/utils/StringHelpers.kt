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

@file:Suppress("unused")

package com.sandrabot.sandra.utils

import net.dv8tion.jda.api.entities.User
import net.dv8tion.jda.api.interactions.DiscordLocale
import net.dv8tion.jda.api.utils.MarkdownSanitizer
import java.io.InputStream
import kotlin.time.Duration

private val DIGIT_REGEX = Regex("""\d+""")
private val DOUBLE_REGEX = Regex("""[,.]""")
private val DECIMAL_REGEX = Regex("""(\d+\.\d{2})\d+(.*)""")
private val SPACE_REGEX = Regex("""\s+""")

fun String.bold() = "**${this}**"
fun String.italics() = "_${this}_"
fun String.underline() = "__${this}__"
fun String.spoiler() = "||${this}||"
fun String.strike() = "~~${this}~~"

fun String.escape(single: Boolean = true): String = MarkdownSanitizer.escape(this, single)
fun String.sanitize(): String = MarkdownSanitizer.sanitize(this)
fun String.removeExtraSpaces(): String = replace(SPACE_REGEX, " ").trim()
fun String.splitSpaces(limit: Int = 0): List<String> = split(SPACE_REGEX, limit)

fun String.truncate(maxLength: Int) = if (length > maxLength) {
    substring(0, maxLength - 3).substringBeforeLast(' ') + "..."
} else this

fun User.format(): String = "**${effectiveName.sanitize()}**"
fun Number.format(): String = "**%,d**".format(this).replace(",", "**,**")
fun Double.format(): String = "**%,.2f**".format(this).replace(DOUBLE_REGEX, "**$0**")
fun Duration.format(): String = toString().replace(DECIMAL_REGEX, "$1$2").replace(DIGIT_REGEX, "**$0**")

fun User.probableLocale(): DiscordLocale =
    mutualGuilds.groupingBy { it.locale }.eachCount().maxByOrNull { it.value }?.key ?: DiscordLocale.ENGLISH_US

fun <T> useResourceStream(path: String, block: InputStream.() -> T): T =
    object {}.javaClass.classLoader.getResourceAsStream(path)?.use(block)
        ?: throw IllegalArgumentException("Unable to load resource: $path")
