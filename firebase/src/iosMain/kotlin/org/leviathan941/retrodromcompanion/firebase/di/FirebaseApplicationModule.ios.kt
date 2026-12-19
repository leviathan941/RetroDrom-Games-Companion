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

package org.leviathan941.retrodromcompanion.firebase.di

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ContributesTo
import org.leviathan941.retrodromcompanion.firebase.push.PushRegistration
import org.leviathan941.retrodromcompanion.firebase.push.internal.FirebasePushMessaging
import org.leviathan941.retrodromcompanion.firebase.push.internal.FirebasePushRegistration
import org.leviathan941.retrodromcompanion.notification.PushMessaging

@BindingContainer
@ContributesTo(AppScope::class)
public abstract class FirebaseApplicationModule {
    @Binds
    internal abstract val FirebasePushMessaging.bindPushMessaging: PushMessaging

    @Binds
    internal abstract val FirebasePushRegistration.bindPushRegistration: PushRegistration
}
