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

package com.sandrabot.sandra.constants

/**
 * Represents the different types of events that can be logged.
 */
enum class EventType(val emoji: String) {

    /**
     * All events are included in this type.
     */
    ALL(Emojis.FOLDER),

    /**
     * Events related to automatic moderation.
     */
    AUTO_MOD(Emojis.MOD),

    /**
     * Events related to bans.
     */
    BAN(Emojis.BAN),

    /**
     * Events related to emojis.
     */
    EMOJI(Emojis.FUN),

    /**
     * Events related to invites.
     */
    INVITE(Emojis.INVITE),

    /**
     * Events related to members.
     */
    MEMBER(Emojis.USER),

    /**
     * Events related to messages.
     */
    MESSAGE(Emojis.CHAT),

    /**
     * Events related to polls.
     */
    POLL(Emojis.PROMPT),

    /**
     * Events related to guild security.
     */
    SECURITY(Emojis.NOTICE),

    /**
     * Events related to stickers.
     */
    STICKER(Emojis.IMAGE),

}
