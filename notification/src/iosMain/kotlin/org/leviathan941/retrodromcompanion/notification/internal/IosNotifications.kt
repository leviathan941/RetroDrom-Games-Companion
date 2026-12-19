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

package org.leviathan941.retrodromcompanion.notification.internal

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.leviathan941.retrodromcompanion.common.logging.Logger
import org.leviathan941.retrodromcompanion.notification.NotificationData
import org.leviathan941.retrodromcompanion.notification.NotificationTap
import org.leviathan941.retrodromcompanion.notification.NotificationTaps
import org.leviathan941.retrodromcompanion.notification.Notifications
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

private val logger = Logger.withTag("IosNotifications")

@Inject
@SingleIn(AppScope::class)
internal class IosNotifications :
    Notifications,
    NotificationTaps {

    private val center = UNUserNotificationCenter.currentNotificationCenter()

    private val mutableLastTap = MutableStateFlow<NotificationTap?>(null)
    override val lastTap: StateFlow<NotificationTap?> = mutableLastTap.asStateFlow()

    // The center keeps its delegate weakly, so this app-scoped object holds it.
    private val delegate = NotificationCenterDelegate { deepLink ->
        mutableLastTap.value = NotificationTap(deepLink)
    }

    init {
        center.delegate = delegate
    }

    override fun show(data: NotificationData) {
        val content = UNMutableNotificationContent().apply {
            // iOS has no channels to name an untitled notification after; the system heads it
            // with the app's name instead.
            data.title?.let { setTitle(it) }
            setBody(data.message)
            data.channelId?.let { setThreadIdentifier(it) }
            setUserInfo(data.payloadData.toMap<Any?, Any?>())
            setSound(UNNotificationSound.defaultSound)
        }
        val request = UNNotificationRequest.requestWithIdentifier(
            identifier = Uuid.random().toString(),
            content = content,
            trigger = null,
        )
        // The system itself drops the request when the user has not authorised notifications.
        center.addNotificationRequest(request) { error ->
            if (error != null) {
                logger.w { "Notification not shown: ${error.localizedDescription}" }
            }
        }
    }
}
