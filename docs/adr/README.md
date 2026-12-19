# Architecture decision records

One file per decision that constrains later work. Numbered, append-only: supersede a record
with a new one rather than rewriting history.

Status values: `Proposed` (needs a decision), `Accepted`, `Superseded by NNNN`.

| # | Decision | Status |
| --- | --- | --- |
| [0001](0001-dependency-injection-metro.md) | Dependency injection: Hilt → Metro | Accepted |
| [0002](0002-navigation-library.md) | Navigation library: Navigation 2 → Navigation 3 | Accepted |
| [0003](0003-logging-kermit.md) | Logging: `android.util.Log` → Kermit | Accepted |
| [0004](0004-room3.md) | Persistence: Room 2.x → Room 3 | Accepted |
| [0005](0005-http-engine-selection.md) | HTTP engine selection: `ktor-client-engine-defaults` | Accepted |
| [0006](0006-build-logic-included-build.md) | Build logic: convention plugins in an included `build-logic` build | Accepted |
| [0007](0007-ios-app-direct-framework-integration.md) | iOS app: an Xcode project at `iosApp/` with direct framework integration | Accepted |
| [0008](0008-ios-push-firebase-swiftpm-import.md) | Push on iOS: the Firebase iOS SDK through the Kotlin SwiftPM import, in `:firebase` | Accepted |
