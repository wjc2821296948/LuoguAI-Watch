# Interconnect communication test

## Official requirements

Xiaomi's Vela interconnect API exposes a singleton connection through system.interconnect. The watch can send data with connect.send and receive Android messages through connect.onmessage. The connection also exposes onopen, onclose and onerror callbacks.

The official documentation explicitly requires:
- The package field in the Vela manifest must match the Android application package name.
- The Vela Quick App signature must use the same signing identity as the paired Android app.

This repository uses top.lrate.luoguaiwatch for both projects.

Official references:
- https://iot.mi.com/vela/quickapp/zh/features/network/interconnect.html
- https://iot.mi.com/vela/quickapp/zh/guide/other/faq.html

## Test protocol

1. Install Mi Fitness and pair the Xiaomi Smart Band 10.
2. Download the APK and RPK from the same GitHub Actions run.
3. Install the Android APK on the phone.
4. Install the RPK on the band using the supported third-party app installation flow.
5. Open LuoguAI-Watch on the band and keep the Android companion app available.
6. Tap Send HELLO on the band.
7. The Android app should display the received HELLO and automatically reply WORLD.
8. The band should display WORLD and report success.

If an older build is already installed and the signature differs, uninstall the old test app and old quick app before installing the pair from the same workflow run.

## Important constraints

- The GitHub Actions build currently uses a temporary debug signing key. It is suitable for a paired test build, not a permanent release identity.
- The official SDK sample is downloaded during build. Its AAR is not committed to this repository.
- The emulator may not reproduce phone-to-band interconnect reliably. Real-device testing is required.
- This demo does not bypass Xiaomi's package/signature checks or require Root/LSPosed.
