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

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSBundle
import swiftPMImport.org.leviathan941.retrodromcompanion.firebase.FIRApp
import swiftPMImport.org.leviathan941.retrodromcompanion.firebase.FIRMessaging

/**
 * The resource Firebase reads its project settings from. It is git-ignored, so a build without
 * it runs with push turned off instead of crashing in `FIRApp.configure()`.
 */
private const val GOOGLE_SERVICE_INFO = "GoogleService-Info"

internal fun hasFirebaseConfiguration(): Boolean =
    NSBundle.mainBundle.pathForResource(GOOGLE_SERVICE_INFO, ofType = "plist") != null

/**
 * Returns Firebase Messaging, or `null` when Firebase is not configured: every Firebase call
 * before `FIRApp.configure()` fails.
 */
@OptIn(ExperimentalForeignApi::class)
internal fun firebaseMessagingOrNull(): FIRMessaging? =
    FIRApp.defaultApp()?.let { FIRMessaging.messaging() }
