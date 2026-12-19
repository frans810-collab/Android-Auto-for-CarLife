# Delivery status

## What was investigated

The supplied `app-release (36).apk` is a Kotlin APK with one DEX file and native libraries for `arm64-v8a`, `armeabi-v7a`, `x86`, and `x86_64`. Its manifest identifies package `com.kurdautocar.app`, version `1.0.36`, and these visible transport components.

- Android Auto head-unit service and Android Auto starter accessibility service
- Baidu CarLife service and experimental ICCOA service
- USB accessory activity, Bluetooth and Wi-Fi Direct discovery
- Media listener, microphone, audio routing, touch accessibility, Quick Settings tile, boot/reconnect receiver, and diagnostics/reporting
- Permissions for Bluetooth, nearby Wi-Fi, USB, audio recording, media projection, foreground services, notifications, battery optimization, and overlay access

The package contains protocol-facing code and native codecs. Appearance alone was not treated as evidence that a transport feature works.

## What this delivery contains

Kurd Auto Link is a separate Android Studio project with application ID `com.kurdautolink.app` and version `1.0.0`. It is derived from the Apache-2.0 FT implementation by OneAboveAll1964, with the required `NOTICE` and attribution retained. The project has its own branding, local-only diagnostics policy, and documentation.

The source includes the existing CarLife and ICCOA protocol implementations, USB and Wi-Fi transports, automatic Bluetooth-triggered startup/reconnection, Android Auto projection integration, video sizing and frame-rate controls, audio and microphone relays, touch mapping, media controls, reverse/park actions, accessibility helpers, and report generation.

## Feature status

| Area | Status in source | Tested in this delivery |
|---|---|---|
| Wired CarLife over USB | Implemented in inherited transport code | Build and static inspection only |
| Wireless CarLife over hotspot/Wi-Fi Direct | Implemented in inherited transport code | Build and static inspection only |
| ICCOA Carlink | Experimental implementation | Build and static inspection only |
| Android Auto projection | Implemented through the phone's Android Auto head-unit server | Build and static inspection only |
| Automatic start and reconnect | Implemented through Bluetooth/boot receivers and service retry logic | Build and static inspection only |
| Full-screen video, FPS, bitrate, resolution | Implemented in projection settings and encoder pipeline | Build and static inspection only |
| Audio, media, microphone, calls | Implemented where the car protocol provides the channel | Build and static inspection only |
| Touch and steering-wheel controls | Implemented through protocol input and accessibility services | Build and static inspection only |
| Diagnostics | Implemented with local logs and report export | Build and static inspection only |
| Samsung Galaxy S26 Ultra + Toyota Corolla Levin Hybrid 2024 + Hangsheng T3_3000C | Requires physical verification | Not available in this environment |

The APK is installable and debug-signed. A physical car test is still required before claiming reliable compatibility. The head unit speaks CarLife or ICCOA, so this project bridges Android Auto through that transport instead of pretending the Linux head unit natively supports Android Auto.

## Build verification

- `:app:assembleGithubDebug` completed successfully with Android Gradle Plugin 8.13.1, Kotlin 2.3.20, compile SDK 36, and min SDK 29.
- The APK package and internal Kotlin namespace are `com.kurdautolink.app`.
- The APK label is `Kurd Auto Link`.
- APK Signature Scheme v2 verification passed.
- The build emitted deprecation and API warnings only.
- The full JVM unit-test task was started, but the Gradle test worker did not complete in this environment. Its results are not claimed as passing.

## Known limitations

No vehicle, phone, or Android Auto session was available for this run. Wireless pairing, USB accessory negotiation, audio routing, microphone capture, steering-wheel events, screen mirroring, and Android Auto projection therefore remain unverified for this exact hardware combination. Release signing is also not configured because no owner keystore was supplied. The delivered APK uses the Android SDK debug key.





