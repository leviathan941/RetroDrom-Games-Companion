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

package org.leviathan941.retrodromcompanion.app

import dev.zacsweers.metro.createGraphFactory
import org.leviathan941.retrodromcompanion.app.di.IosAppGraph
import org.leviathan941.retrodromcompanion.app.licenses.AppLibrariesSource
import org.leviathan941.retrodromcompanion.firebase.push.PushRegistration
import org.leviathan941.retrodromcompanion.notification.NotificationTaps

/**
 * Builds the [SharedApplication] from what only the application module can see: its version
 * name and the license list generated from its classpath.
 */
public fun SharedApplication(
    appVersionName: String,
    appLibrariesSource: AppLibrariesSource,
): SharedApplication {
    val appGraph = createGraphFactory<IosAppGraph.Factory>().create(
        appVersionName = appVersionName,
        appLibrariesSource = appLibrariesSource,
    )
    // Android's push registration starts itself: the system runs its FirebaseMessagingService.
    return SharedApplication(appGraph, onPlatformCreate = appGraph.pushRegistration::start)
}

/**
 * The app's push registration, for the iOS app to pass on what its application delegate receives.
 */
public val SharedApplication.pushRegistration: PushRegistration
    get() = iosAppGraph.pushRegistration

/**
 * The notifications the user taps, for the iOS app to open the post one points at.
 */
public val SharedApplication.notificationTaps: NotificationTaps
    get() = iosAppGraph.notificationTaps

// Only IosAppGraph is ever built on iOS.
private val SharedApplication.iosAppGraph: IosAppGraph
    get() = appGraph as IosAppGraph
