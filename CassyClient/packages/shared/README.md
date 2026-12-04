# Cassy shared core

KMP berbagi logika dengan UI OS native. Android memakai `:shared` langsung; Swift Package iOS memakai XCFramework. Versi mengikuti build Gradle di `apps/android`. Room/Keystore/NSD tetap Android; Keychain/Bonjour/lifecycle tetap Apple. Backend tetap sumber kebenaran harga dan transaksi.

Saat ini dipakai: pencarian katalog lintas kata pada POS Android dan pencarian nama pada fondasi SwiftUI; timeout Ktor Android memakai konfigurasi common. Tidak ada klaim pairing station, offline grant atau failover telah selesai.

Windows/Linux dari `apps/android`:

```powershell
./gradlew.bat :shared:jvmTest :app:testDevDebugUnitTest --no-daemon --max-workers=1
```

macOS dengan Xcode 26.0 dan JDK 17:

```sh
cd CassyClient/apps/android
./gradlew :shared:assembleCassySharedReleaseXCFramework --no-daemon --max-workers=2
mkdir -p ../ios/Frameworks
cp -R ../../packages/shared/build/XCFrameworks/release/CassyShared.xcframework ../ios/Frameworks/
cd ../ios
xcodebuild -scheme CassyPOS -destination 'generic/platform=iOS Simulator' build CODE_SIGNING_ALLOWED=NO
```

Targets: Android library plugin resmi, JVM untuk common tests, iosArm64, iosSimulatorArm64, iosX64 untuk runner Intel. Jangan commit Frameworks/build. Keberhasilan JVM tidak membuktikan native framework atau aplikasi iOS lulus.
