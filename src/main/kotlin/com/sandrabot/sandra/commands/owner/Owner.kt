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

package com.sandrabot.sandra.commands.owner

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.Logger
import com.sandrabot.sandra.entities.Command
import com.sandrabot.sandra.events.CommandEvent
import com.sandrabot.sandra.events.asEphemeral
import com.sandrabot.sandra.utils.awardExperience
import com.sandrabot.sandra.utils.format
import dev.minn.jda.ktx.coroutines.await
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import org.slf4j.LoggerFactory
import java.io.File
import kotlin.system.exitProcess
import com.sandrabot.sandra.constants.Emojis as Emotes
import kotlinx.coroutines.future.await as awaitFuture

@Suppress("unused")
class Owner : Command() {

    override suspend fun execute(event: CommandEvent) = Unit

    /**
     * Update the avatar for the currently signed-in account.
     */
    class Avatar : Command(arguments = "[@image:attachment]") {
        override suspend fun execute(event: CommandEvent) {
            // acknowledge the interaction before continuing, it might take some time
            event.deferReply().await()
            // quick and dirty check to see if the attachment is probably an image
            val attachment = event.arguments.attachment("image")!!.takeIf { it.isImage } ?: run {
                event.sendFailure("attachment must be an image").queue()
                return
            }
            // check the reported file size before attempting to retrieve it
            if (attachment.size shr 20 >= 10) {
                event.sendFailure("image must be smaller than 10mb").queue()
                return
            }
            // attempt to download the image as an icon for easy uploading
            val image = try {
                attachment.proxy.downloadAsIcon().awaitFuture()
            } catch (t: Throwable) {
                if (t is CancellationException) {
                    currentCoroutineContext().ensureActive()
                }
                event.sendFailure("download failed: ${t.message}").queue()
                return
            }
            // upload the new image and respond whether it was successful or not
            event.jda.selfUser.manager.setAvatar(image).flatMap {
                event.sendSuccess("that should do the trick!")
            }.onErrorFlatMap { event.sendFailure("upload failed: ${it.message}") }.queue()
        }
    }

    /**
     * Download all emojis from the target guild.
     */
    class Emojis : Command(arguments = "[@guild:text]") {
        override suspend fun execute(event: CommandEvent) {
            // check against the cache to verify the guild exists and is accessible
            val guild = event.sandra.shards.getGuildById(event.arguments.text("guild")!!) ?: run {
                event.replyFailure("couldn't access guild").queue()
                return
            }
            // attempt to retrieve all available emojis from the guild
            val emojis = guild.retrieveEmojis().await() ?: run {
                event.replyFailure("couldn't access emojis").queue()
                return
            }
            // check if the list of emojis is empty
            if (emojis.isEmpty()) {
                event.replyFailure("no emojis available").queue()
                return
            }
            val folder = File("emojis/${guild.id}/")
            // make sure that we can access the folder we're going to save the files to, otherwise try to make one
            if (folder.exists() && folder.isDirectory && folder.canRead() && folder.canWrite() || folder.mkdirs()) {
                // send a message to indicate that the download has started, along with the total number of emojis
                event.replyEmoji(Emotes.LOADING, "downloading **${guild.name}** emojis... (**${emojis.size}**)").await()
                for (emoji in emojis) {
                    // it appears that every emoji url will return a webp now, regardless of isAnimated
                    emoji.image.downloadToFile(folder.resolve("${emoji.name}.webp")).awaitFuture()
                }
                val folderList = folder.listFiles() ?: emptyArray()
                val folderSize = folderList.sumOf { it.length() } shr 10
                val content = "download complete (${folderList.size.format()} files, ${folderSize.format()}kB)"
                // edit the original download message with the completed statistics
                event.hook.editOriginal("${Emotes.SUCCESS} $content").queue()
            } else event.replyFailure("couldn't access folder").queue()
        }
    }

    /**
     * Leave a particular guild.
     */
    class Leave : Command(arguments = "[@guild:text]") {
        override suspend fun execute(event: CommandEvent) {
            val guild = event.sandra.shards.getGuildById(event.arguments.text("guild")!!) ?: run {
                event.replyFailure("couldn't access guild").queue()
                return
            }
            guild.leave().flatMap { event.replySuccess("left guild ${guild.name}") }.onErrorFlatMap {
                event.replyFailure("couldn't leave guild")
            }.queue()
        }
    }

    /**
     * Create a list of all current guilds.
     */
    class List : Command() {
        override suspend fun execute(event: CommandEvent) {
            val list = event.sandra.shards.guildCache.sortedByDescending { it.memberCount }.joinToString("\n") {
                "%19d %,7d %s".format(it.idLong, it.memberCount, it.name)
            }
            event.reply("```\n$list\n```").queue()
        }
    }

    /**
     * Allows developers to fix level issues that may
     * occur after awarding large amounts of experience.
     */
    class Levels : Command(arguments = "[user]") {
        override suspend fun execute(event: CommandEvent) {
            val user = event.arguments.user() ?: event.user
            val config = event.sandra.config[user]
            val oldExperience = config.experience
            val oldLevel = config.level

            while (config.awardExperience(0)) {
                // all the magic already happens within the award method
            }

            val difference = (config.level - oldLevel).format()
            val expDifference = (oldExperience - config.experience).format()
            event.reply("user **${user.name}** gained $difference levels using $expDifference xp").queue()
        }
    }

    /**
     * This command enables the developers to terminate the application.
     */
    class Shutdown : Command() {
        override suspend fun execute(event: CommandEvent) {
            event.reply("goodbye :3").asEphemeral().await()
            exitProcess(0)
        }
    }

    /**
     * Enables debug mode by setting the logger level to DEBUG.
     */
    class Debug : Command(subgroup = "log") {
        override suspend fun execute(event: CommandEvent) {
            (LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME) as Logger).level = Level.DEBUG
            event.reply("debug logging enabled").asEphemeral().queue()
        }
    }

    /**
     * Represents a command that sets the logging level to INFO.
     */
    class Info : Command(subgroup = "log") {
        override suspend fun execute(event: CommandEvent) {
            (LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME) as Logger).level = Level.INFO
            event.reply("info logging enabled").asEphemeral().queue()
        }
    }

    /**
     * Represents a command that sets the logging level to TRACE.
     */
    class Trace : Command(subgroup = "log") {
        override suspend fun execute(event: CommandEvent) {
            (LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME) as Logger).level = Level.TRACE
            event.reply("trace logging enabled").asEphemeral().queue()
        }
    }

}
