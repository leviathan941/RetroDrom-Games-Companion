# 0008 — Push on iOS: the Firebase iOS SDK through the Kotlin SwiftPM import, in `:firebase`

**Status:** Accepted (2026-12-19)

## Context

C3 brings push notifications to iOS. Android receives them through `:firebase`: the Firebase
Cloud Messaging SDK in FID mode (`firebase_messaging_installation_id_enabled`), topic
subscriptions behind `:notification`'s `PushMessaging`, whose `suspend` functions return whether
the push service confirmed the change. The app persists a subscription and reports a failure on
that result, which is why A7e rejected every library that drops it (library audit,
`firebase-messaging` row). The server sends to the same FCM topic for both platforms, so iOS
needs FCM too, not plain APNs.

What iOS needs, whichever SDK route is taken:

1. **Firebase set up** at launch (`FirebaseApp.configure()`, reading `GoogleService-Info.plist`).
2. **APNs registration**: `registerForRemoteNotifications` and the device token handed to FCM.
   Both run in the application delegate, which a SwiftUI app gets through
   `@UIApplicationDelegateAdaptor` (ADR-0007). Apple's registration needs no user permission;
   showing alerts does, and Calf already asks for it.
3. **FID mode**, as on Android: `FirebaseMessagingInstallationIdEnabled` = `YES` in `Info.plist`,
   and `MessagingDelegate.messaging(_:didReceiveRegistration:)`, called at each start with the
   installation ID, where the saved topics are subscribed again, as Android's
   `MessagingService.onRegistered` does.
4. **Topic subscribe and unsubscribe with their result**: `FIRMessaging`'s
   `subscribeToTopic:completion:` and `unsubscribeFromTopic:completion:` report an `NSError`.
5. **Display and tap.** FCM's notification messages reach iOS as APNs alerts: the system shows
   them in the background, and C2's `ForegroundPresentationDelegate` already presents them in
   the foreground. Android shows nothing for data-only messages, so iOS needs no
   `Notifications.show` call for a push at all. A tap reaches the same delegate's
   `didReceiveNotificationResponse`, whose `userInfo` carries the payload's `post_id`.

Points 4 and 5 are Kotlin today or easily so; points 1–3 touch the SDK and the app delegate. The
Firebase Apple SDK is distributed only as a Swift package since 13.0 (12.19.0 was the last
CocoaPods release; ADR-0007 has no CocoaPods anyway). Current release: 13.3.0 (2026-12-09),
iOS 15.0 and Xcode 26.2 minimum, which the app already meets (deployment target 15.0, Xcode 27).
`FirebaseMessaging` is an Objective-C target, so Kotlin/Native could bind it.

### Options

**A. The Swift package in `iosApp`, Firebase called from Swift, Kotlin behind a bridge.**
`iosApp` adds `https://github.com/firebase/firebase-ios-sdk` (product `FirebaseMessaging`, from
13.3.0), pinned in the committed `Package.resolved`. Swift does points 1–3 in an app delegate and
a `MessagingDelegate`, and implements a small public Kotlin interface (two methods, each taking
a topic name and a completion callback) that the Kotlin `PushMessaging` wraps into its
`suspend` contract. Swift passes it to `createSharedApplication()`, which hands it to
`IosAppGraph.Factory`, as it does the version name.

- Adds: one Swift package, which links `FirebaseCore`, `FirebaseInstallations`,
  `GoogleUtilities`, `GoogleDataTransport` and `nanopb` into the app (Xcode resolves Firebase's
  whole package graph but builds only these). No Gradle artifact.
- Why it is needed: it is Firebase's only supported Apple distribution, and FCM is how the
  server reaches the topic.
- For: Firebase's documented integration, nothing experimental; every SDK feature, FID mode
  included, is reachable as Firebase documents it; the completion handler is used directly;
  the SDK version is the app's, not a header copy's.
- Against: about a hundred lines of Swift that ktlint and detekt do not check; a Kotlin interface
  in the framework's headers whose only implementer is Swift (Kotlin's `suspend` cannot be
  implemented from Swift, so it takes callbacks); the Firebase version lives in Xcode, not
  `libs.versions.toml`.

**B. The same package imported into Kotlin through the Kotlin Gradle plugin's SwiftPM import.**
A KMP module declares `swiftPMDependencies { swiftPackage(firebase-ios-sdk, FirebaseMessaging) }`
on its Apple targets; Kotlin calls `FIRMessaging` and implements `FIRMessagingDelegateProtocol`
itself, and `./gradlew :<module>:integrateLinkagePackage` edits the Xcode project to link the
package. Only the app delegate's token hand-off stays in Swift. Hand-written cinterop (downloading
Firebase's XCFramework zip, a `.def` file, linker flags for the test binaries) is the older form
of this option and strictly more work.

- Adds: the same Swift package, resolved by Gradle, plus a Gradle-generated linkage package
  in `iosApp`. No Maven artifact.
- For: all logic in Kotlin; `:firebase` could hold both platforms' Firebase code.
- Against: the feature is **Alpha** (documented against Kotlin 2.5.0-RC2; the project is on
  2.5.0); untried here with direct integration (`embedAndSignAppleFrameworkForXcode`), with the
  `iosSimulatorArm64Test` binaries, which would have to link Firebase, and with `build`, which
  would resolve Swift packages; a Gradle task rewriting `project.pbxproj`. `:firebase` is
  Android-only, so it first needs a source-set move, a stage of its own.

**C. GitLive's `dev.gitlive:firebase-messaging`.** Re-checked against 3.0.0's module metadata
and sources (published 2026-12-07; the audit row evaluated 2.7.0 and 3.0.0-alpha02). 3.0.0 adds
an Android-SDK-shaped layer, `com.google.firebase.messaging.FirebaseMessaging`, whose
`subscribeToTopic` returns a GitLive `Task`, so the result is no longer lost there; the
`dev.gitlive` layer still returns `Unit`. On Apple it is built on option B's SwiftPM import:
its `swiftpm-metadata.json` declares `firebase-ios-sdk` from 13.1.1, product `FirebaseMessaging`.

- Adds: `dev.gitlive:firebase-messaging`, `firebase-app`, `firebase-common` 3.0.0 and
  `kotlinx-serialization-core`, plus everything option B adds. Its Android variant pulls
  `firebase-bom` 34.18.0 and `kotlinx-coroutines-play-services`.
- For: one Kotlin API on both platforms if Android also moved to it.
- Against: everything against B, plus a third-party layer; it has no FID mode (`register()` is
  declared "not available yet", and there is no registration delegate), so point 3 still needs
  its `ios` escape hatch to `FIRMessaging`, at which point it adds nothing over B. Moving
  Android to it would be a dependency swap, a stage of its own.

## Decision

**Option B**, chosen by the user over A, which this record had recommended: the app's push logic
stays in Kotlin, and on both platforms in `:firebase`, at the price of an Alpha build feature.

- **C3a** moves `:firebase` to KMP source sets under `retrodrom.kmp-library`, its Android code in
  `androidMain`, with no behaviour change and no dependency change.
- **C3** declares `firebase-ios-sdk`'s `FirebaseMessaging` in `:firebase`'s `swiftPMDependencies`
  and adds its `iosMain`: the iOS `PushMessaging` on `FIRMessaging`'s completion handlers, a
  `FIRMessagingDelegateProtocol` that subscribes the saved topics again on registration (FID
  mode), and the binding that replaces C0's placeholder in `IosAppGraph`. The re-subscription
  Android's `MessagingService` does moves to `commonMain` where both platforms can call it.
- Swift keeps only what must be the application delegate's: it hands the APNs device token to a
  public Kotlin function. Firebase set-up and `registerForRemoteNotifications` are called from
  Kotlin at start, or from Swift where the SDK requires the delegate.
- If the SwiftPM import cannot link Firebase into the app with direct integration, or breaks the
  gate in a way that cannot be fixed in the build script, C3 stops and this record is revisited
  in favour of A; nothing in C3a depends on B.

## Consequences

- The app needs a `GoogleService-Info.plist` for `org.segowski.retrodromgames` (git-ignored,
  like `app/android/google-services.json`), an APNs authentication key uploaded to the Firebase
  project, an Apple development team, and the Push Notifications capability
  (`aps-environment` entitlement). Without them no FCM push arrives, on a device or a simulator;
  `xcrun simctl push` payloads still exercise display and tap.
- The build resolves a Swift package: Gradle runs SwiftPM, which needs Xcode and network access
  on the first build, and the pinned versions are committed. `integrateLinkagePackage` edits
  `iosApp`'s project file; its output is committed with C3. The Firebase version is declared in
  `:firebase`'s build script, not in `libs.versions.toml`, unless the DSL accepts a catalog value.
- Swizzling is turned off (`FirebaseAppDelegateProxyEnabled` = `NO`): the app delegate hands
  FCM the APNs token itself, and Firebase does not proxy the notification center delegate that
  Kotlin sets. Firebase's `appDidReceiveMessage` only feeds Analytics, which the app does not
  use.
- A tap's `post_id` becomes a deep link in `:notification`'s delegate and reaches
  `MainViewController`, replacing C1's `deepLink = null`. A tap while the app runs opens the post
  on a new back stack, as Android's `FLAG_ACTIVITY_CLEAR_TOP` does by recreating the activity.
- The in-app license list does not show the Firebase iOS SDK: AboutLibraries reads Gradle
  artifacts, not Swift packages (C0 noted this).
- Option A remains the fallback, and the one to take if the SwiftPM import is withdrawn.
