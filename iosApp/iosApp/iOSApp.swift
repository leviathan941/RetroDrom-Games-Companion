//
// RetroDrom Games Companion
// Copyright (C) 2026 Alexey Kuzin <amkuzink@gmail.com>.
//
// This program is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by
// the Free Software Foundation, either version 3 of the License, or
// (at your option) any later version.
//
// This program is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program.  If not, see <https://www.gnu.org/licenses/>.
//

import RetroDromCompanion
import SwiftUI
import UIKit

@main
struct IOSApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) private var appDelegate

    var body: some Scene {
        WindowGroup {
            ContentView(sharedApplication: appDelegate.sharedApplication)
        }
    }
}

final class AppDelegate: NSObject, UIApplicationDelegate {
    // Built once per process and started at launch, as Android's Application does. SwiftUI
    // creates the delegate with the app, before the launch finishes.
    let sharedApplication = IosApplicationKt.createSharedApplication()

    override init() {
        super.init()
        sharedApplication.onCreate()
    }

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        // Needs no permission: the user's answer to the notification request only decides
        // whether pushes are shown.
        application.registerForRemoteNotifications()
        return true
    }

    func application(
        _ application: UIApplication,
        didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data
    ) {
        sharedApplication.didRegisterForRemoteNotifications(deviceToken: deviceToken)
    }

    func application(
        _ application: UIApplication,
        didFailToRegisterForRemoteNotificationsWithError error: Error
    ) {
        sharedApplication.didFailToRegisterForRemoteNotifications(error: error)
    }
}
