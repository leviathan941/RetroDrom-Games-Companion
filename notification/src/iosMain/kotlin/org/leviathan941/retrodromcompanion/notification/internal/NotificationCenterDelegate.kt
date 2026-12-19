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

import org.leviathan941.retrodromcompanion.notification.POST_ID_PAYLOAD_DATA_KEY
import org.leviathan941.retrodromcompanion.notification.extractDeeplink
import platform.UserNotifications.UNNotification
import platform.UserNotifications.UNNotificationDefaultActionIdentifier
import platform.UserNotifications.UNNotificationPresentationOptionBanner
import platform.UserNotifications.UNNotificationPresentationOptionList
import platform.UserNotifications.UNNotificationPresentationOptionSound
import platform.UserNotifications.UNNotificationPresentationOptions
import platform.UserNotifications.UNNotificationResponse
import platform.UserNotifications.UNUserNotificationCenter
import platform.UserNotifications.UNUserNotificationCenterDelegateProtocol
import platform.darwin.NSObject

/**
 * Presents notifications that arrive while the app is in the foreground, which iOS otherwise
 * hides; Android shows them in any state. Reports a tap on a notification that carries a post
 * to [onDeepLinkTapped], with the post's deep link.
 */
internal class NotificationCenterDelegate(
    private val onDeepLinkTapped: (deepLink: String) -> Unit,
) : NSObject(),
    UNUserNotificationCenterDelegateProtocol {

    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        willPresentNotification: UNNotification,
        withCompletionHandler: (UNNotificationPresentationOptions) -> Unit,
    ) {
        withCompletionHandler(
            UNNotificationPresentationOptionBanner or
                UNNotificationPresentationOptionList or
                UNNotificationPresentationOptionSound,
        )
    }

    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        didReceiveNotificationResponse: UNNotificationResponse,
        withCompletionHandler: () -> Unit,
    ) {
        if (didReceiveNotificationResponse.actionIdentifier ==
            UNNotificationDefaultActionIdentifier
        ) {
            // A push's data and a local notification's payload both sit in userInfo, as
            // Android's extras do.
            val userInfo = didReceiveNotificationResponse.notification.request.content.userInfo
            extractDeeplink(
                data = null,
                postId = userInfo[POST_ID_PAYLOAD_DATA_KEY] as? String,
            )?.let(onDeepLinkTapped)
        }
        withCompletionHandler()
    }
}
