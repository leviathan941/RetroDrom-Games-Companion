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

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.leviathan941.retrodromcompanion.common.di.ApplicationCoroutineScope
import org.leviathan941.retrodromcompanion.common.logging.Logger
import org.leviathan941.retrodromcompanion.firebase.push.PushRegistration
import org.leviathan941.retrodromcompanion.notification.PushMessaging
import org.leviathan941.retrodromcompanion.preferences.PreferencesRepository
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.darwin.NSObject
import swiftPMImport.org.leviathan941.retrodromcompanion.firebase.FIRApp
import swiftPMImport.org.leviathan941.retrodromcompanion.firebase.FIRMessaging
import swiftPMImport.org.leviathan941.retrodromcompanion.firebase.FIRMessagingDelegateProtocol

private val logger = Logger.withTag("FirebasePushRegistration")

/**
 * Registers with Firebase Cloud Messaging by the Firebase installation ID (FID mode, the app's
 * `FirebaseMessagingInstallationIdEnabled`), as Android's `MessagingService` does.
 */
@Inject
@SingleIn(AppScope::class)
@OptIn(ExperimentalForeignApi::class)
internal class FirebasePushRegistration(
    private val pushMessaging: PushMessaging,
    private val preferencesRepository: PreferencesRepository,
    @param:ApplicationCoroutineScope private val coroutineScope: CoroutineScope,
) : PushRegistration {

    // Firebase Messaging keeps its delegate weakly, so this app-scoped object holds it.
    private val delegate = RegistrationDelegate(::onRegistered)

    override fun start() {
        if (!hasFirebaseConfiguration()) {
            logger.w { "The app has no GoogleService-Info.plist, push notifications are off" }
            return
        }
        FIRApp.configure()
        FIRMessaging.messaging().delegate = delegate
    }

    override fun onDeviceTokenReceived(deviceToken: NSData) {
        // FCM registers the app instance with APNs by this token; with method swizzling turned
        // off (FirebaseAppDelegateProxyEnabled) nothing else hands it over.
        firebaseMessagingOrNull()?.APNSToken = deviceToken
    }

    override fun onDeviceTokenFailed(error: NSError) {
        logger.e { "Could not register for remote notifications: ${error.localizedDescription}" }
    }

    private fun onRegistered(installationId: String?) {
        logger.d { "Registered with FID: $installationId" }
        coroutineScope.launch {
            pushMessaging.subscribeToSavedTopics(preferencesRepository)
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private class RegistrationDelegate(
    private val onRegistered: (installationId: String?) -> Unit,
) : NSObject(),
    FIRMessagingDelegateProtocol {

    // Called at each start and whenever the registration changes.
    override fun messaging(
        messaging: FIRMessaging,
        didReceiveRegistration: String?,
    ) {
        onRegistered(didReceiveRegistration)
    }
}
