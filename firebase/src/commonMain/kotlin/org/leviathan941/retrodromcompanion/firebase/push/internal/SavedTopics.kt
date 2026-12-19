/*
 * RetroDrom Games Companion
 * Copyright (C) 2026 Alexey Kuzin <amkuzink@gmail.com>.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.leviathan941.retrodromcompanion.firebase.push.internal

import kotlinx.coroutines.flow.first
import org.leviathan941.retrodromcompanion.notification.PushMessaging
import org.leviathan941.retrodromcompanion.preferences.PreferencesRepository

/**
 * Subscribes this device again to every topic the user subscribed to, as saved in
 * [preferencesRepository]. A new push registration starts with no subscriptions.
 */
internal suspend fun PushMessaging.subscribeToSavedTopics(
    preferencesRepository: PreferencesRepository,
) {
    preferencesRepository.ui.first().subscribedPushTopics
        .mapNotNull { PushMessaging.Topic.fromValue(it) }
        .forEach { subscribeToTopic(it) }
}
