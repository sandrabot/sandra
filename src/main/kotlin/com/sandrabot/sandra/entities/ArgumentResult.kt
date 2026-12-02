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

import com.sandrabot.sandra.constants.Category
import net.dv8tion.jda.api.entities.*
import net.dv8tion.jda.api.entities.channel.concrete.NewsChannel
import net.dv8tion.jda.api.entities.channel.concrete.StageChannel
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel
import net.dv8tion.jda.api.entities.emoji.RichCustomEmoji
import kotlin.time.Duration

/**
 * Wrapper class for using the objects provided by [parseArguments].
 * Use the method with the corresponding name for the desired type.
 * * If no name is given, the type name will be assumed.
 * * If the argument was not parsed or failed to parse, any attempt to read it will return `null`.
 */
@Suppress("unused")
class ArgumentResult(val results: Map<String, Any>) {

    /**
     * Additional way to check if an argument is present, other than the Elvis operator.
     *
     * @return `true` if the argument is present, `false` otherwise.
     */
    operator fun contains(name: String): Boolean = name in results

    /**
     * Returns the argument with the [name] cast as [T].
     * * If the wrong type is expected, a casting exception will be thrown.
     *   This is intended to help you find possible bugs.
     * * If the argument is missing or failed to parse, `null` will be returned.
     */
    inline fun <reified T> get(name: String): T? = if (name in results) results[name] as T else null

    override fun toString(): String = results.toString()

    /* JDA Objects */

    fun attachment(name: String = "attachment"): Message.Attachment? = get(name)
    fun channel(name: String = "channel"): TextChannel? = get(name)
    fun mentionable(name: String = "mentionable"): IMentionable? = get(name)
    fun emoji(name: String = "emoji"): RichCustomEmoji? = get(name)
    fun member(name: String = "member"): Member? = get(name)
    fun news(name: String = "news"): NewsChannel? = get(name)
    fun role(name: String = "role"): Role? = get(name)
    fun stage(name: String = "stage"): StageChannel? = get(name)
    fun user(name: String = "user"): User? = get(name)
    fun voice(name: String = "voice"): VoiceChannel? = get(name)

    /* Sandra Objects */

    fun command(name: String = "command"): Command? = get(name)
    fun category(name: String = "category"): Category? = get(name)

    /* Native Objects */

    fun boolean(name: String = "boolean"): Boolean? = get(name)
    fun double(name: String = "double"): Double? = get(name)
    fun duration(name: String = "duration"): Duration? = get(name)
    fun integer(name: String = "integer"): Long? = get(name)
    fun text(name: String = "text"): String? = get(name)

}
