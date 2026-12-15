# Development

## Local requirements

For Android: JDK 17, Gradle 8.7, Android SDK Platform 35 and Build Tools supplied by Android Gradle Plugin.

For Vela: Node.js 18 and npm. The Vela project uses aiot-toolkit.

A full IDE is optional. The first build is designed for GitHub Actions so development does not require installing Android Studio or the Vela IDE on the phone.

## Build Android locally

From the repository root:

1. Run scripts/fetch-xiaomi-sdk.sh.
2. Run gradle -p android :app:assembleDebug.

The Xiaomi SDK AAR is downloaded from the official Xiaomi interconnect demo archive and verified against the SHA-256 pinned in the fetch script.

## Build Vela locally

From the repository root:

1. Place a matching Android signing certificate and private key in watch/sign/debug/.
2. Run npm install in watch/.
3. Run npm run build in watch/.

The private key and certificate are intentionally ignored by Git. Never copy a real release key into a public repository.

## GitHub Actions

The build-demo workflow builds the Android APK, exports the matching temporary debug certificate, builds the Vela RPK, and uploads both artifacts together.
