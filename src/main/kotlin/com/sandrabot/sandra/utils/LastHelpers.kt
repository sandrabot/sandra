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

package com.sandrabot.sandra.utils

import com.sandrabot.sandra.constants.Emojis
import com.sandrabot.sandra.entities.lastfm.ImageHolder
import com.sandrabot.sandra.entities.lastfm.ImageSize
import com.sandrabot.sandra.events.CommandEvent
import com.sandrabot.sandra.events.asEphemeral
import io.ktor.client.call.*
import io.ktor.client.request.*
import kotlinx.coroutines.*
import net.dv8tion.jda.api.entities.User
import java.awt.Color
import java.io.InputStream
import javax.imageio.ImageIO

/**
 * Attempts to calculate the "true" average color of the image, given the [size].
 *
 * @see findTrueAverageColor
 */
suspend fun ImageHolder.tryAverageColor(size: ImageSize): Color? = withContext(Dispatchers.IO) {
    try {
        val url = getImageUrl(size) ?: return@withContext null
        val stream = HTTP_CLIENT.get(url).body<InputStream>()
        findTrueAverageColor(ImageIO.read(stream))
    } catch (t: Throwable) {
        // unable to decode the image
        if (t is CancellationException) {
            currentCoroutineContext().ensureActive()
        }
        null
    }
}

/**
 * Ensures that the target user has previously entered a valid Last.fm username.
 */
fun CommandEvent.verifyLastUser(): Pair<User, String>? {
    val targetUser = arguments.user() ?: user
    // make sure the user has entered their last.fm username
    val username = sandra.config[targetUser].lastUsername
    return if (username != null) Pair(targetUser, username) else {
        val key = if (targetUser == user) "missing_username" else "missing_other"
        replyEmoji(Emojis.LASTFM, getAny("core.lastfm.$key", targetUser)).asEphemeral().queue()
        null
    }
}
