// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_firebase",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "_firebase",
      type: .none,
      targets: ["_firebase"]
    )
  ],
  dependencies: [
    .package(
      url: "https://github.com/firebase/firebase-ios-sdk.git",
      from: "13.3.0"
    )
  ],
  targets: [
    .target(
      name: "_firebase",
      dependencies: [
        .product(
          name: "FirebaseMessaging",
          package: "firebase-ios-sdk"
        )
      ]
    )
  ]
)
