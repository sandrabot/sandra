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
import com.sandrabot.sandra.constants.Emojis
import com.sandrabot.sandra.constants.EventType
import com.sandrabot.sandra.constants.FeatureFlag
import com.sandrabot.sandra.entities.LocaleContext
import com.sandrabot.sandra.utils.*
import dev.minn.jda.ktx.coroutines.await
import dev.minn.jda.ktx.events.CoroutineEventListener
import dev.minn.jda.ktx.messages.MessageCreate
import kotlinx.coroutines.delay
import net.dv8tion.jda.api.Permission
import net.dv8tion.jda.api.audit.ActionType
import net.dv8tion.jda.api.audit.AuditLogEntry
import net.dv8tion.jda.api.entities.Guild
import net.dv8tion.jda.api.entities.channel.middleman.GuildMessageChannel
import net.dv8tion.jda.api.events.GenericEvent
import net.dv8tion.jda.api.events.automod.AutoModExecutionEvent
import net.dv8tion.jda.api.events.automod.AutoModRuleCreateEvent
import net.dv8tion.jda.api.events.automod.AutoModRuleDeleteEvent
import net.dv8tion.jda.api.events.automod.AutoModRuleUpdateEvent
import net.dv8tion.jda.api.events.emoji.EmojiAddedEvent
import net.dv8tion.jda.api.events.emoji.EmojiRemovedEvent
import net.dv8tion.jda.api.events.emoji.update.EmojiUpdateNameEvent
import net.dv8tion.jda.api.events.guild.GuildBanEvent
import net.dv8tion.jda.api.events.guild.GuildUnbanEvent
import net.dv8tion.jda.api.events.guild.invite.GuildInviteCreateEvent
import net.dv8tion.jda.api.events.guild.invite.GuildInviteDeleteEvent
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent
import net.dv8tion.jda.api.events.guild.member.GuildMemberRemoveEvent
import net.dv8tion.jda.api.events.guild.member.GuildMemberRoleAddEvent
import net.dv8tion.jda.api.events.guild.member.GuildMemberRoleRemoveEvent
import net.dv8tion.jda.api.events.guild.member.update.GuildMemberUpdateAvatarEvent
import net.dv8tion.jda.api.events.guild.member.update.GuildMemberUpdateFlagsEvent
import net.dv8tion.jda.api.events.guild.member.update.GuildMemberUpdateNicknameEvent
import net.dv8tion.jda.api.events.guild.member.update.GuildMemberUpdateTimeOutEvent
import net.dv8tion.jda.api.events.guild.update.GuildUpdateSecurityIncidentActionsEvent
import net.dv8tion.jda.api.events.guild.update.GuildUpdateSecurityIncidentDetectionsEvent
import net.dv8tion.jda.api.events.message.MessageBulkDeleteEvent
import net.dv8tion.jda.api.events.message.MessageDeleteEvent
import net.dv8tion.jda.api.events.message.MessageUpdateEvent
import net.dv8tion.jda.api.events.message.poll.MessagePollVoteAddEvent
import net.dv8tion.jda.api.events.message.poll.MessagePollVoteRemoveEvent
import net.dv8tion.jda.api.events.sticker.GuildStickerAddedEvent
import net.dv8tion.jda.api.events.sticker.GuildStickerRemovedEvent
import net.dv8tion.jda.api.events.sticker.update.GuildStickerUpdateDescriptionEvent
import net.dv8tion.jda.api.events.sticker.update.GuildStickerUpdateNameEvent
import net.dv8tion.jda.api.exceptions.ErrorHandler
import net.dv8tion.jda.api.exceptions.ErrorResponseException
import net.dv8tion.jda.api.requests.ErrorResponse
import net.dv8tion.jda.api.utils.messages.MessageCreateData
import org.slf4j.LoggerFactory
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class LoggingListener(val sandra: Sandra) : CoroutineEventListener {

    override suspend fun onEvent(event: GenericEvent) {
        // detect what type of event this is, and whether we should act upon it
        when (event) {
            // feature: auto mod logging
            is AutoModExecutionEvent -> onAutoModExecution(event)
            is AutoModRuleCreateEvent -> onAutoModRuleCreate(event)
            is AutoModRuleDeleteEvent -> onAutoModRuleDelete(event)
            is AutoModRuleUpdateEvent -> onAutoModRuleUpdate(event)

            // feature: security incident logging
            is GuildUpdateSecurityIncidentActionsEvent -> onUpdateSecurityActions(event)
            is GuildUpdateSecurityIncidentDetectionsEvent -> onUpdateSecurityDetections(event)

            // feature: emoji creation and edit history
            is EmojiAddedEvent -> onEmojiAdded(event)
            is EmojiRemovedEvent -> onEmojiRemoved(event)
            is EmojiUpdateNameEvent -> onEmojiUpdateName(event)

            // feature: sticker creation and updates
            is GuildStickerAddedEvent -> onGuildStickerAdded(event)
            is GuildStickerRemovedEvent -> onGuildStickerRemoved(event)
            is GuildStickerUpdateNameEvent -> onGuildStickerUpdateName(event)
            is GuildStickerUpdateDescriptionEvent -> onGuildStickerUpdateDescription(event)

            // feature: invite creation and deletion
            is GuildInviteCreateEvent -> onGuildInviteCreate(event)
            is GuildInviteDeleteEvent -> onGuildInviteDelete(event)

            // feature: log bans and unbans
            is GuildBanEvent -> onGuildBan(event)
            is GuildUnbanEvent -> onGuildUnban(event)

            // feature: member joins, leaves, and updates
            is GuildMemberJoinEvent -> onGuildMemberJoin(event)
            is GuildMemberRemoveEvent -> onGuildMemberRemove(event)
            is GuildMemberRoleAddEvent -> onGuildMemberRoleAdd(event)
            is GuildMemberRoleRemoveEvent -> onGuildMemberRoleRemove(event)
            is GuildMemberUpdateAvatarEvent -> onGuildMemberUpdateAvatar(event)
            is GuildMemberUpdateFlagsEvent -> onGuildMemberUpdateFlags(event)
            is GuildMemberUpdateNicknameEvent -> onGuildMemberUpdateNickname(event)
            is GuildMemberUpdateTimeOutEvent -> onGuildMemberUpdateTimeOut(event)

            // feature: deleted messages and edit history
            is MessageBulkDeleteEvent -> onMessageBulkDelete(event)
            is MessageDeleteEvent -> onMessageDelete(event)
            is MessageUpdateEvent -> onMessageUpdate(event)

            // feature: poll announcements and vote history
            is MessagePollVoteAddEvent -> onMessagePollVoteAdd(event)
            is MessagePollVoteRemoveEvent -> onMessagePollVoteRemove(event)
        }
    }

    private suspend fun sendEvent(
        guild: Guild, eventType: EventType, actionType: ActionType?, provider: (AuditLogEntry?) -> MessageCreateData,
    ) {
        // only continue if the logging feature is actually enabled
        val config = sandra.config[guild].takeIf { it.loggingEnabled } ?: return
        // consult with the access manager to determine if this feature is available
        if (isFeatureRestricted(sandra, guild.idLong, FeatureFlag.LOGGING)) return
        // filter channels that are subscribed to this event
        val channels = config.channels.filterValues {
            eventType in it.eventsEnabled || EventType.ALL in it.eventsEnabled
        }.takeUnless { it.isEmpty() } ?: return // we can stop here if nobody is actually subscribed
        // determine if we can provide the audit log entry
        val auditEntry = if (actionType != null && guild.selfMember.hasPermission(Permission.VIEW_AUDIT_LOGS)) {
            delay(200.milliseconds) // race condition, allow discord time to generate the audit log entry
            try { // attempt to retrieve the latest audit log entry for this action type
                guild.retrieveAuditLogs().type(actionType).limit(1).await().firstOrNull()?.takeUnless {
                    // only accept the latest entry if it was created within the last second
                    System.currentTimeMillis() - it.timeCreated.toInstant().toEpochMilli() > 1_000
                }
            } catch (_: ErrorResponseException) {
                null // nothing we can really do if this fails
            }
        } else null
        // generate the message content for this log event
        val message = provider(auditEntry)
        // send the message to each subscriber
        for (id in channels.keys.take(3)) { // prevent spam, only allow 3 subscribers per guild per event
            // remove stale channel data if the channel doesn't exist anymore
            val channel = guild.getGuildChannelById(id) ?: config.channels.remove(id)
            // verify that messages can be sent to this channel
            if (channel !is GuildMessageChannel || !channel.canTalk()) continue
            LOGGER.debug("Dispatching event message {} | {} | {} | {}", eventType, channel, guild, message.content)
            channel.sendMessage(message).setAllowedMentions(emptySet()).queue(null, ERROR_HANDLER)
        }
    }

    private suspend fun sendEventMessage(
        guild: Guild, eventType: EventType, actionType: ActionType?, emoji: String? = null,
        provider: (AuditLogEntry?, LocaleContext) -> String,
    ) = sendEvent(guild, eventType, actionType) { entry ->
        val now = System.currentTimeMillis() / 1_000 // current time in seconds
        val content = provider(entry, LocaleContext(guild.locale, "logging"))
        MessageCreate("${emoji ?: eventType.emoji} <t:$now:T> <t:$now:R> $content")
    }

    private suspend fun onAutoModExecution(event: AutoModExecutionEvent) {}
    private suspend fun onAutoModRuleCreate(event: AutoModRuleCreateEvent) {}
    private suspend fun onAutoModRuleDelete(event: AutoModRuleDeleteEvent) {}
    private suspend fun onAutoModRuleUpdate(event: AutoModRuleUpdateEvent) {}

    // TODO review this implementation, prone to misrepresenting the context
    private suspend fun onUpdateSecurityActions(event: GuildUpdateSecurityIncidentActionsEvent) =
        sendEventMessage(event.guild, EventType.SECURITY, null) { _, context ->
            val oldValues = mapOf(
                "invites" to event.oldValue?.invitesDisabledUntil,
                "direct_messages" to event.oldValue?.directMessagesDisabledUntil,
            ).filterValues { it != null }
            val newValues = mapOf(
                "invites" to event.newValue?.invitesDisabledUntil,
                "direct_messages" to event.newValue?.directMessagesDisabledUntil,
            ).filterValues { it != null }
            if (newValues.size > oldValues.size) {
                val actions = newValues.keys.subtract(oldValues.keys).map { context.getAny("core.phrases.$it") }
                val timestamp = newValues.values.firstOrNull()?.toEpochSecond()
                context["security_action", actions.joinToString("** & **"), "<t:$timestamp:s>"]
            } else {
                val actions = oldValues.keys.subtract(newValues.keys).map { context.getAny("core.phrases.$it") }
                context["security_action_restore", actions.joinToString("** & **")]
            }
        }

    // TODO review this implementation, prone to misrepresenting the context
    private suspend fun onUpdateSecurityDetections(event: GuildUpdateSecurityIncidentDetectionsEvent) =
        sendEventMessage(event.guild, EventType.SECURITY, null) { _, context ->
            val oldValues = mapOf(
                "raid" to event.oldValue?.timeDetectedRaid,
                "dm_spam" to event.oldValue?.timeDetectedDmSpam,
            ).filterValues { it != null }
            val newValues = mapOf(
                "raid" to event.newValue?.timeDetectedRaid,
                "dm_spam" to event.newValue?.timeDetectedDmSpam,
            ).filterValues { it != null }
            if (newValues.size > oldValues.size) {
                val actions = newValues.keys.subtract(oldValues.keys).map { context.getAny("core.$it") }
                val timestamp = newValues.values.firstOrNull()?.toEpochSecond()
                context["security_detection", actions.joinToString("** & **"), "<t:$timestamp:s>"]
            } else {
                val actions = oldValues.keys.subtract(newValues.keys).map { context.getAny("core.$it") }
                context["security_detection_restore", actions.joinToString("** & **")]
            }
        }

    private suspend fun onEmojiAdded(event: EmojiAddedEvent) = sendEventMessage(
        event.guild, EventType.EMOJI, ActionType.EMOJI_CREATE, event.emoji.asMention
    ) { entry, context ->
        val someone = entry?.user ?: context.getSomeone().italics()
        context["emoji_create", someone, event.emoji.name]
    }

    private suspend fun onEmojiRemoved(event: EmojiRemovedEvent) =
        sendEventMessage(event.guild, EventType.EMOJI, ActionType.EMOJI_DELETE) { entry, context ->
            val someone = entry?.user ?: context.getSomeone().italics()
            context["emoji_delete", someone, event.emoji.name]
        }

    private suspend fun onEmojiUpdateName(event: EmojiUpdateNameEvent) = sendEventMessage(
        event.guild, EventType.EMOJI, ActionType.EMOJI_UPDATE, event.emoji.asMention
    ) { entry, context ->
        val someone = entry?.user ?: context.getSomeone().italics()
        context["emoji_rename", someone, event.newValue, event.oldValue]
    }

    private suspend fun onGuildStickerAdded(event: GuildStickerAddedEvent) =
        sendEventMessage(event.guild, EventType.STICKER, ActionType.STICKER_CREATE) { entry, context ->
            val someone = entry?.user ?: context.getSomeone().italics()
            context["sticker_create", someone, event.sticker.name]
        }

    private suspend fun onGuildStickerRemoved(event: GuildStickerRemovedEvent) =
        sendEventMessage(event.guild, EventType.STICKER, ActionType.STICKER_DELETE) { entry, context ->
            val someone = entry?.user ?: context.getSomeone().italics()
            context["sticker_delete", someone, event.sticker.name]
        }

    private suspend fun onGuildStickerUpdateName(event: GuildStickerUpdateNameEvent) =
        sendEventMessage(event.guild, EventType.STICKER, ActionType.STICKER_UPDATE) { entry, context ->
            val someone = entry?.user ?: context.getSomeone().italics()
            context["sticker_rename", someone, event.newValue, event.oldValue]
        }

    private suspend fun onGuildStickerUpdateDescription(event: GuildStickerUpdateDescriptionEvent) =
        sendEventMessage(event.guild, EventType.STICKER, ActionType.STICKER_UPDATE) { entry, context ->
            val someone = entry?.user ?: context.getSomeone().italics()
            if (event.newValue.isEmpty()) {
                context["sticker_description_remove", someone, event.sticker.name, event.oldValue]
            } else context["sticker_description", someone, event.sticker.name, event.newValue]
        }

    private suspend fun onGuildInviteCreate(event: GuildInviteCreateEvent) =
        sendEventMessage(event.guild, EventType.INVITE, ActionType.INVITE_CREATE) { entry, context ->
            val parts = mutableListOf<String>()
            // determine if this invite has an expiration date
            if (event.invite.maxAge > 0) {
                // add the expiration timestamp to the message parts
                parts += "<t:${event.invite.timeCreated.toEpochSecond() + event.invite.maxAge}:R>"
            }
            // determine if this invite has limited uses
            if (event.invite.maxUses > 0) {
                val tense = context.getPhrase(if (event.invite.maxUses == 1) "use" else "uses")
                val phrase = "${context.getPhrase("after")} ${event.invite.maxUses.format()} $tense"
                // when both conditions are true, join the phrases with a conjunction
                parts += if (parts.isEmpty()) phrase else "${context.getPhrase("or")} $phrase"
            }
            // when there's no conditions, the invite never expires
            if (parts.isEmpty()) parts += "**${context.getPhrase("never")}**"
            // determine who created the invite, to the best of our ability
            val someone = entry?.user ?: context.getSomeone().italics()
            context["invite_create", someone, event.channel, event.invite.code, parts.joinToString()]
        }

    private suspend fun onGuildInviteDelete(event: GuildInviteDeleteEvent) =
        sendEventMessage(event.guild, EventType.INVITE, ActionType.INVITE_DELETE, Emojis.UNINVITE) { entry, context ->
            if (entry != null) {
                val someone = entry.user ?: context.getSomeone().italics()
                context["invite_delete", someone, event.channel, event.code]
            } else context["invite_expire", event.channel, event.code]
        }

    private suspend fun onGuildBan(event: GuildBanEvent) =
        sendEventMessage(event.guild, EventType.BAN, ActionType.BAN) { entry, context ->
            val someone = entry?.user ?: context.getSomeone().italics()
            val reason = entry?.reason ?: context.getDefaultReason()
            context["ban", someone, event.user, event.user.id, reason]
        }

    private suspend fun onGuildUnban(event: GuildUnbanEvent) =
        sendEventMessage(event.guild, EventType.BAN, ActionType.UNBAN) { entry, context ->
            val someone = entry?.user ?: context.getSomeone().italics()
            val reason = entry?.reason ?: context.getDefaultReason()
            context["unban", someone, event.user, event.user.id, reason]
        }

    private suspend fun onGuildMemberJoin(event: GuildMemberJoinEvent) =
        sendEventMessage(event.guild, EventType.MEMBER, null, Emojis.JOIN) { _, context ->
            val timestamp = event.user.timeCreated.toEpochSecond()
            context["member_join", event.user, event.user.id, "<t:$timestamp:R>"]
        }

    private suspend fun onGuildMemberRemove(event: GuildMemberRemoveEvent) =
        sendEventMessage(event.guild, EventType.MEMBER, ActionType.KICK, Emojis.LEAVE) { entry, context ->
            if (entry != null && entry.targetIdLong == event.user.idLong) {
                val someone = entry.user ?: context.getSomeone().italics()
                val reason = entry.reason ?: context.getDefaultReason()
                context["kick", someone, event.user, event.user.id, reason]
            } else {
                val formatted = event.member?.takeIf { it.hasTimeJoined() }?.let {
                    (System.currentTimeMillis() / 1_000 - it.timeJoined.toEpochSecond()).seconds.format()
                } ?: "*${context.getPhrase("some_time")}*"
                context["member_leave", event.user, event.user.id, formatted]
            }
        }

    private suspend fun onGuildMemberRoleAdd(event: GuildMemberRoleAddEvent) {}
    private suspend fun onGuildMemberRoleRemove(event: GuildMemberRoleRemoveEvent) {}
    private suspend fun onGuildMemberUpdateAvatar(event: GuildMemberUpdateAvatarEvent) {}
    private suspend fun onGuildMemberUpdateFlags(event: GuildMemberUpdateFlagsEvent) {}
    private suspend fun onGuildMemberUpdateNickname(event: GuildMemberUpdateNicknameEvent) {}
    private suspend fun onGuildMemberUpdateTimeOut(event: GuildMemberUpdateTimeOutEvent) {}

    private suspend fun onMessageBulkDelete(event: MessageBulkDeleteEvent) {}
    private suspend fun onMessageDelete(event: MessageDeleteEvent) {}
    private suspend fun onMessageUpdate(event: MessageUpdateEvent) {}

    private suspend fun onMessagePollVoteAdd(event: MessagePollVoteAddEvent) {}
    private suspend fun onMessagePollVoteRemove(event: MessagePollVoteRemoveEvent) {}

    private companion object {
        private val LOGGER = LoggerFactory.getLogger(LoggingListener::class.java)
        private val ERROR_HANDLER = ErrorHandler().ignore(
            ErrorResponse.MISSING_ACCESS, ErrorResponse.MISSING_PERMISSIONS, ErrorResponse.UNKNOWN_CHANNEL
        )
    }

}
