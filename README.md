# Android Auto for CarLife

Android Auto for CarLife is an independent Android application built from the Apache-2.0 licensed FT transport implementation, with a separate package identity, branding, and local-only diagnostics. It turns a phone into the phone side of Baidu CarLife or experimental ICCOA Carlink so a compatible Chinese-market head unit can show Android Auto, a mirrored phone screen, media, touch input, and vehicle controls.

## Current build

- Application ID `com.kurdautolink.app`
- Android 10 or newer
- Dark, light, and automatic themes
- CarLife over hotspot, Wi-Fi Direct, and USB
- Experimental ICCOA Carlink support
- Android Auto head-unit projection, audio, microphone, touch, steering-wheel media keys, and reverse/park actions where the car protocol exposes them
- Local diagnostics and report export
- No ads, accounts, analytics SDK, or remote telemetry

## Build

Open this folder in Android Studio or run `gradlew.bat assembleGithubDebug`. The project uses the Android Gradle Plugin and downloads dependencies from Google Maven and Maven Central. Create a local `keystore.properties` from `keystore.properties.example` for a release-signed build. The debug APK is signed by the Android SDK debug key.

The installable debug APK produced for this delivery is in the sibling `apk` folder. Physical compatibility with the Toyota Corolla Levin Hybrid 2024 and Hangsheng T3_3000C still requires the owner's Samsung Galaxy S26 Ultra and vehicle for testing.

## Attribution and license

The transport implementation is derived from [FT by OneAboveAll1964](https://github.com/OneAboveAll1964/ft-app), licensed under Apache License 2.0. The required `NOTICE` file and attribution are included. Android Auto for CarLife's branding, package identity, local diagnostics policy, and project documentation are maintained separately.

