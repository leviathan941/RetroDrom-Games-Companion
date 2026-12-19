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

package org.leviathan941.retrodromcompanion.firebase.push

import platform.Foundation.NSData
import platform.Foundation.NSError

/**
 * Registers this app instance for push notifications, which on iOS takes the app's own part:
 * starting at launch and passing on what the application delegate receives from the system.
 */
public interface PushRegistration {
    /**
     * Starts the registration. Call once, when the app starts.
     */
    public fun start()

    /**
     * Passes on the device token the system gave the app when it registered for remote
     * notifications.
     */
    public fun onDeviceTokenReceived(deviceToken: NSData)

    /**
     * Passes on the error the system reported when the app could not register for remote
     * notifications.
     */
    public fun onDeviceTokenFailed(error: NSError)
}
