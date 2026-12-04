// swift-tools-version: 6.0
import PackageDescription

let package = Package(
    name: "CassyPOS",
    defaultLocalization: "id",
    platforms: [
        .iOS(.v18)
    ],
    products: [
        .library(
            name: "CassyPOSCore",
            targets: ["CassyPOSCore"]
        )
    ],
    targets: [
        .target(
            name: "CassyPOSCore",
            dependencies: ["CassyShared"],
            path: "Sources/CassyPOS"
        ),
        .binaryTarget(
            name: "CassyShared",
            path: "Frameworks/CassyShared.xcframework"
        ),
        .testTarget(
            name: "CassyPOSCoreTests",
            dependencies: ["CassyPOSCore"],
            path: "Tests/CassyPOSTests"
        )
    ]
)
