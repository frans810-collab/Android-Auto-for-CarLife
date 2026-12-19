# Supplied APK investigation

Source file inspected: `app-release (36).apk`.

| Observation | Result |
|---|---|
| Package | `com.kurdautocar.app` |
| Version | `1.0.36` |
| DEX files | One `classes.dex` |
| Native ABIs | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` |
| Protocol packages visible in manifest | Baidu CarLife, Huawei HiCar, Google Android Auto projection, and an ICCOA service |
| Main activities | Main, USB Car, wake, share |
| Services | CarLife, ICCOA, Android Auto head unit, media listener, two accessibility services |
| Receivers | Boot, package replacement, Bluetooth ACL connection |
| Transport permissions | Bluetooth, nearby Wi-Fi, USB accessory, network, audio recording, media projection, foreground services, notifications, overlay, battery optimization |

The original package is useful as a black-box reference for visible interfaces and declared integrations. Its binary cannot serve as the editable source project. The new project uses documented Apache-2.0 source instead of copying its APK internals.

