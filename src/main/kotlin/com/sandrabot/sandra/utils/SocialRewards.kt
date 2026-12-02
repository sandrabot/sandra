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

import com.sandrabot.sandra.config.ChannelConfig
import com.sandrabot.sandra.config.ExperienceConfig
import com.sandrabot.sandra.config.GuildConfig
import com.sandrabot.sandra.config.UserConfig
import com.sandrabot.sandra.events.CommandEvent
import com.sandrabot.sandra.events.asEphemeral
import net.dv8tion.jda.api.entities.User
import kotlin.math.roundToInt
import kotlin.math.roundToLong

// This file contains a collection of utility methods for handling social rewards.
// All logic used to determine behavior for social features should be located in one place.

/**
 * This list calculates how many experience points are needed for each level up.
 * The current level is used as the index to find the goal for the next level up.
 */
val EXPERIENCE_LEVEL_GOALS: List<Int> by lazy {
    var (increment, step) = 100 to 55
    generateSequence {
        val goal = increment.also {
            increment += step
            step += 10
        }
        // once we reach overflow, we have found the max level
        if (goal < 0) null else goal
    }.toList()
}

/**
 * Generate a random number between 15 and 25, apply the
 * multiplier, then round to the nearest absolute integer.
 *
 * @return A random number of experience points.
 */
fun randomExperience(multiplier: Double = 1.0): Int = ((15..25).random() * multiplier).roundToInt()

/**
 * Determine the appropriate experience multiplier for the current context.
 *
 * When no [channel] is given, return the guild multiplier.
 * If [experienceCompounds] is enabled, multiply the guild and channel multipliers.
 * Otherwise, return the channel multiplier, unless it's the default value, then return the guild multiplier.
 *
 * @return The calculated multiplier
 */
fun GuildConfig.computeMultiplier(channel: ChannelConfig? = null): Double = when {
    channel == null -> experienceMultiplier
    experienceCompounds -> experienceMultiplier * channel.experienceMultiplier
    channel.experienceMultiplier != 1.0 -> channel.experienceMultiplier
    else -> experienceMultiplier
}

/**
 * Determine whether experience points should be awarded to this context.
 * Users are eligible to receive global and guild experience points once every 60 seconds.
 *
 * @return `true` after a minute has passed since [experienceLast].
 */
fun ExperienceConfig.canExperience() = System.currentTimeMillis() >= experienceLast + 60_000 // 1 minute

/**
 * Award the given [amount] of experience points to the current context.
 *
 * @return `true` if the user leveled up from the added experience.
 */
fun ExperienceConfig.awardExperience(amount: Int): Boolean {
    experience += amount // add the new experience to the old value
    experienceLast = System.currentTimeMillis() // update the experience timer
    val goal = EXPERIENCE_LEVEL_GOALS[level] // get the current experience goal
    // check if the new experience amount reached this goal
    return if (experience >= goal) {
        experience -= goal // reset the experience counter and keep any rollover
        level++ // increment the current level
        true // signify to the caller there was a level up
    } else false
}

/**
 * Determine whether this user is able to give a reputation point to another user.
 * Users are eligible to send a reputation point once every 20 hours.
 *
 * @return `true` after 20 hours has passed since [reputationLast].
 */
fun UserConfig.canReputation() = System.currentTimeMillis() >= reputationLast + 72_000_000 // 20 hours

/**
 * Determine whether this user is able to receive a daily cash reward.
 * Users are eligible to claim daily rewards once every 20 hours.
 *
 * @return `true` after 20 hours has passed since [dailyLast].
 */
fun UserConfig.canDaily() = System.currentTimeMillis() >= dailyLast + 72_000_000 // 20 hours

/**
 * Determine whether this user is able to continue their daily streak.
 * To keep their streak, users must claim their daily within 24 hours of the last daily.
 *
 * @return `true` before 24 hours has passed since [dailyLast].
 */
fun UserConfig.canDailyStreak() = System.currentTimeMillis() <= dailyLast + 86_400_000 // 24 hours

/**
 * Before awarding daily cash rewards, update the user's streak information.
 * The streak is either incremented or reset based on the time since [dailyLast].
 * After updating the streak, the user's longest streak and [dailyLast] is also updated.
 *
 * @see canDailyStreak
 */
fun UserConfig.updateDailyStreak() {
    if (canDailyStreak()) { // if the last daily was awarded within the last 24 hours
        dailyStreak++ // increment the streak
    } else dailyStreak = 0 // the streak is lost and reset
    if (dailyStreak > dailyLongestStreak) { // if the new streak beats their record
        dailyLongestStreak = dailyStreak // update the longest streak
    }
    dailyLast = System.currentTimeMillis() // update the daily timer
}

/**
 * Determine the amount of cash to award the user when claiming their daily reward.
 * A multiplier is applied to the base reward depending on the user's current streak.
 *
 * @return The daily cash amount.
 */
fun UserConfig.computeDailyReward(): Long {
    val multiplier = 1.0 + (0.33 * dailyStreak)
    return (200 * multiplier).roundToLong()
}

/**
 * Ensure that the target user for this interaction is not a bot,
 * not a system account, and not the caller of the command.
 *
 * Used by social commands where the target user is
 * intended to be any person other than the caller.
 *
 * @return The target [User] when all conditions are met, otherwise `null`.
 */
fun CommandEvent.validateTargetUser(): User? {
    // the calling commands usually require the user argument
    val targetUser = arguments.user() ?: user
    return if (targetUser.isBot || targetUser.isSystem) {
        // prevent bots from receiving rewards and creating data profiles
        replyNotice(get("no_bots")).asEphemeral().queue()
        null
    } else if (targetUser == user) {
        // prevent users from interacting with themselves
        replyNotice(get("no_self")).asEphemeral().queue()
        null
    } else targetUser
}
