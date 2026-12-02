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

package com.sandrabot.sandra.commands.social

import com.sandrabot.sandra.constants.Emojis
import com.sandrabot.sandra.entities.Command
import com.sandrabot.sandra.events.CommandEvent
import com.sandrabot.sandra.events.asEphemeral
import com.sandrabot.sandra.utils.format
import com.sandrabot.sandra.utils.validateTargetUser
import dev.minn.jda.ktx.events.await
import dev.minn.jda.ktx.messages.MessageCreate
import kotlinx.coroutines.withTimeoutOrNull
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent
import kotlin.time.Duration.Companion.minutes

@Suppress("unused")
class Transfer : Command("[@amount:integer] [@user]") {

    override suspend fun execute(event: CommandEvent) {

        val targetUser = event.validateTargetUser() ?: return
        // this is guaranteed to be non-null since it's required
        val amount = event.arguments.integer("amount")!!
        // make sure the user actually has enough money to give away
        if (amount > event.userConfig.cash) {
            event.replyNotice(event.get("no_funds")).asEphemeral().queue()
            return
        }

        // confirm with the user that this is what they actually want to do
        event.reply(MessageCreate(useComponentsV2 = true) {
            container {
                text(event.get("confirmation", Emojis.NOTICE, amount.format(), targetUser))
                separator(isDivider = false)
                actionRow {
                    dangerButton("confirm:${event.id}", event.get("confirm"))
                    secondaryButton("cancel:${event.id}", event.get("cancel"))
                }
                // inform the user that the message will expire in 2 minutes
                text(event.get("expire", "<t:${System.currentTimeMillis() / 1_000 + 120}:R>"))
            }
        }).asEphemeral().queue()

        // wait 2 minutes for the user to confirm the transfer
        val buttonEvent = withTimeoutOrNull(2.minutes) {
            // blocking call to await the next interaction event that matches our buttons
            event.jda.await<ButtonInteractionEvent> { "${event.id}" in it.customId }
        }

        event.hook.deleteOriginal().queue()
        // return early if the interaction timed out or the user selected cancel
        if (buttonEvent == null || "cancel" in buttonEvent.customId) return

        // the user has confirmed, we can start to move the money around
        event.sandra.config[targetUser].cash += amount
        val remaining = event.userConfig.apply { cash -= amount }.cash

        // respond to the button event with a success message
        buttonEvent.reply(MessageCreate(useComponentsV2 = true) {
            container {
                text(event.get("success", Emojis.SUCCESS, amount.format(), targetUser, remaining.format()))
            }
        }).setAllowedMentions(emptySet()).queue()

    }

}
