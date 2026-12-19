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

import dev.zacsweers.metro.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.leviathan941.retrodromcompanion.common.logging.Logger
import org.leviathan941.retrodromcompanion.notification.PushMessaging
import platform.Foundation.NSError
import swiftPMImport.org.leviathan941.retrodromcompanion.firebase.FIRMessaging

@Inject
@OptIn(ExperimentalForeignApi::class)
internal class FirebasePushMessaging : PushMessaging {
    private val logger = Logger.withTag("FirebasePushMessaging")

    override suspend fun subscribeToTopic(topic: PushMessaging.Topic): Boolean =
        changeSubscription(topic, "subscribe to") { messaging, completion ->
            messaging.subscribeToTopic(topic.value, completion)
        }

    override suspend fun unsubscribeFromTopic(topic: PushMessaging.Topic): Boolean =
        changeSubscription(topic, "unsubscribe from") { messaging, completion ->
            messaging.unsubscribeFromTopic(topic.value, completion)
        }

    // Firebase Messaging is not thread-safe: Firebase asks for its calls on the main thread.
    private suspend fun changeSubscription(
        topic: PushMessaging.Topic,
        action: String,
        call: (messaging: FIRMessaging, completion: (NSError?) -> Unit) -> Unit,
    ): Boolean = withContext(Dispatchers.Main) {
        val messaging = firebaseMessagingOrNull()
        if (messaging == null) {
            logger.e { "Firebase is not configured, could not $action topic $topic" }
            return@withContext false
        }
        suspendCoroutine { continuation ->
            call(messaging) { error ->
                if (error == null) {
                    logger.d { "Did $action topic $topic" }
                } else {
                    logger.e { "Failed to $action topic $topic: ${error.localizedDescription}" }
                }
                continuation.resume(error == null)
            }
        }
    }
}
