// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "KotlinMultiplatformLinkedPackage",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "KotlinMultiplatformLinkedPackage",
      type: .none,
      targets: ["KotlinMultiplatformLinkedPackage"]
    )
  ],
  dependencies: [
    .package(path: "subpackages/_app_ios"),
    .package(path: "subpackages/_app_shared"),
    .package(path: "subpackages/_firebase")
  ],
  targets: [
    .target(
      name: "KotlinMultiplatformLinkedPackage",
      dependencies: [
        .product(name: "_app_ios", package: "_app_ios"),
        .product(name: "_app_shared", package: "_app_shared"),
        .product(name: "_firebase", package: "_firebase")
      ]
    )
  ]
)
