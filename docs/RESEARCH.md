# Technical research

## FT by OneAboveAll1964

The supplied candidate repository is a legitimate open-source implementation under Apache License 2.0. Its documentation describes Baidu CarLife phone-side transport over hotspot, Wi-Fi Direct, and USB, experimental ICCOA Carlink support, Android Auto projection through a phone-side head-unit server, audio, microphone, touchscreen input, media keys, resolution/FPS/bitrate settings, and protocol diagnostics. Kurd Auto Link uses this project as its documented transport foundation and retains the required attribution and `NOTICE` file.

Source: https://github.com/OneAboveAll1964/ft-app

## LibAuto by stf-ftw

LibAuto is another documented experimental Android Auto head-unit project. Its README describes wired USB projection, audio/video, touch and gesture input, vehicle sensor emulation, and resolution options, with a vendored AASDK implementation. It is a useful reference for direct Android Auto head-unit work, but its stated device and protocol scope differs from the Linux CarLife/ICCOA head unit in this project.

Source: https://github.com/stf-ftw/LibAuto

## Feasibility conclusion

A direct native Android Auto connection to the Hangsheng Linux head unit cannot be established from the APK or public documentation alone. The practical route is the phone-side CarLife or ICCOA bridge used here. Reliability for the exact Toyota Corolla Levin Hybrid 2024 and Hangsheng T3_3000C pairing remains a physical-test question. The app therefore exposes diagnostics and conservative connection retries instead of claiming compatibility before testing.
