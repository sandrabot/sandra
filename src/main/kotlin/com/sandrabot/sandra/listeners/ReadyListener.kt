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

package com.sandrabot.sandra.listeners

import com.sandrabot.sandra.Sandra
import com.sandrabot.sandra.constants.Constants
import dev.minn.jda.ktx.coroutines.await
import dev.minn.jda.ktx.events.CoroutineEventListener
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import net.dv8tion.jda.api.OnlineStatus
import net.dv8tion.jda.api.entities.Activity
import net.dv8tion.jda.api.events.GenericEvent
import net.dv8tion.jda.api.events.session.ReadyEvent
import org.slf4j.LoggerFactory

class ReadyListener(private val sandra: Sandra) : CoroutineEventListener {

    // keep a total number of shards that have finished loading
    private var shardsReady = 0

    override suspend fun onEvent(event: GenericEvent) {
        // the ready event is the only event that we care about
        if (event is ReadyEvent) onReady(event)
    }

    private suspend fun onReady(event: ReadyEvent) {

        shardsReady++
        val shardInfo = event.jda.shardInfo

        // while loading, shards begin the session with an idle status
        // changing the status signifies that this shard is ready to accept commands
        val status = if (sandra.settings.development) OnlineStatus.DO_NOT_DISTURB else OnlineStatus.ONLINE
        val activity = Activity.customStatus("/help — sandrabot.com [${shardInfo.shardId}]")
        event.jda.presence.setPresence(status, activity)

        // wait until all shards are finished loading before starting services
        if (shardsReady < shardInfo.shardTotal) return

        // i think it would be smart to load subscriptions first
        sandra.subscriptions.start()
        // and then start additional services, if enabled
        if (sandra.settings.apiEnabled) sandra.api?.start()
        if (!sandra.settings.development) sandra.botList.start()

        // now's our time to shine and update slash commands, if enabled
        if (sandra.settings.commandUpdates) try {
            // creating command data requires only top level commands
            val topCommands = sandra.commands.values.filterNot { it.isSubcommand }
            // partition owner commands to prevent them from being widely available to users
            val (owner, global) = topCommands.partition { it.isOwnerOnly }.toList().map { list ->
                list.map { command -> sandra.commands.commandData[command.path] }
            }
            // replace the global command list with the currently loaded commands, make sure we're all on the same page
            val globalCommands = event.jda.updateCommands().addCommands(global).await()
            LOGGER.info("Successfully updated global command list with ${globalCommands.size} commands")
            // replace the owner commands for each of our development servers (if you're reading this you should join)
            Constants.DEVELOPMENT_GUILDS.mapNotNull { sandra.shards.getGuildById(it) }.forEach { guild ->
                val commands = guild.updateCommands().addCommands(owner).await()
                LOGGER.info("Successfully updated owner command list with ${commands.size} commands for ${guild.id}")
            }
        } catch (t: Throwable) {
            if (t is CancellationException) {
                currentCoroutineContext().ensureActive()
            }
            // if we get canceled that would be lame, but don't log that cuz idc
            LOGGER.error("An exception occurred while updating command lists", t)
        } else LOGGER.warn("Slash command updates have been disabled, changes will not be reflected")

        val guilds = "%,d".format(sandra.shards.guildCache.size())
        val members = "%,d".format(sandra.shards.guildCache.sumOf { it.memberCount })
        LOGGER.info("Shard ${shardInfo.shardString} has completed all additional tasks, ready to serve $guilds guilds")
        LOGGER.info("At the time of writing, these guilds have reported a total count of $members members")
        // this is the last ready event we will ever care about, so we don't need this listener anymore
        sandra.shards.removeEventListener(this)

    }

    private companion object {
        private val LOGGER = LoggerFactory.getLogger(ReadyListener::class.java)
    }

}
