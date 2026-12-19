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

package org.leviathan941.retrodromcompanion.app.ios

import org.leviathan941.retrodromcompanion.app.SharedApplication
import org.leviathan941.retrodromcompanion.app.pushRegistration
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.NSError

/**
 * Builds the app's [SharedApplication]. The iOS app calls it once at launch, holds the result
 * and calls [SharedApplication.onCreate] on it.
 */
public fun createSharedApplication(): SharedApplication = SharedApplication(
    appVersionName = bundleVersionName(),
    appLibrariesSource = generatedAppLibrariesSource,
)

/**
 * Passes on the device token the application delegate received in
 * `application(_:didRegisterForRemoteNotificationsWithDeviceToken:)`.
 */
public fun SharedApplication.didRegisterForRemoteNotifications(deviceToken: NSData) {
    pushRegistration.onDeviceTokenReceived(deviceToken)
}

/**
 * Passes on the error the application delegate received in
 * `application(_:didFailToRegisterForRemoteNotificationsWithError:)`.
 */
public fun SharedApplication.didFailToRegisterForRemoteNotifications(error: NSError) {
    pushRegistration.onDeviceTokenFailed(error)
}

private fun bundleVersionName(): String = requireNotNull(
    NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String,
) { "The app bundle has no CFBundleShortVersionString" }
