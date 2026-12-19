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

package org.leviathan941.retrodromcompanion.notification

import kotlinx.coroutines.flow.StateFlow

/**
 * The notifications the user taps, for the app to open what they point at.
 */
public interface NotificationTaps {
    /**
     * The last tap on a notification that points into the app, or `null` before the first.
     * Every tap is a new [NotificationTap], also one on the same link.
     */
    public val lastTap: StateFlow<NotificationTap?>
}

/**
 * A tap on a notification that opens [deepLink].
 */
public class NotificationTap(
    public val deepLink: String,
)
