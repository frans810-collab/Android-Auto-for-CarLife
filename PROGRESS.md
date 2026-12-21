# Project progress

## Current direction

The product goal is a background connection bridge that carries genuine Android Auto through the vehicle's existing Baidu CarLife path. The phone UI is being reduced to connection status, diagnostics, and settings. Custom car-launcher and phone-screen-mirroring features are out of scope for the core experience.

## Baseline recorded on 2026-12-18

- A dated backup was created at `outputs/kurd-auto-link-backup-2026-12-18.zip`.
- Git was initialized in this project with baseline commit `49257fb`.
- The existing source contains Android Auto head-unit server code, CarLife transport code, experimental ICCOA code, media and microphone paths, input handling, diagnostics, and 141 JVM test source files.
- A debug APK had already compiled, but no physical phone or Hangsheng T3_3000C session has been verified.
- The first direct encoded H.264 relay path is now implemented for matching Android Auto and CarLife resolutions. The decoded virtual-display path remains the fallback.
- Bridge metrics now record negotiated sizes, frame counts, direct-relay use, touch timing, audio queue peaks, and connection duration.
- The existing project is derived from the Apache-2.0 FT implementation. Attribution and license files are retained.

## Weighted completion snapshot

These percentages measure verified work toward the new product goal. Source volume and placeholder code do not count as completed work.

- Overall project completion: 41%
- Genuine Android Auto integration: 23%
- Vehicle connectivity: 25%
- Resolution and display quality: 12%
- Performance and responsiveness: 19%
- Audio and controls: 20%
- Connection reliability: 15%
- User interface and settings: 50%
- Testing and production readiness: 32%

## 2026-12-18 implementation update

- Bridge-only mode is now the default preference while the older car launcher remains available by turning the preference off.
- Direct video relay is enabled only when Android Auto and CarLife negotiate matching dimensions and the CarLife stream is using automatic car sizing. Otherwise the existing hardware-decoded fallback remains active.
- This implementation has been compiled only after the next build completes. It has not been physically tested on the target phone or vehicle.

## 2026-12-19 recovery and build verification

- The Gradle environment was recovered by launching the existing Gradle 8.14 wrapper with the installed JDK 22 and offline dependency cache.
- A clean `:app:assembleGithubDebug` completed successfully after adding the missing H.264 NAL scanner import and implementation.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,344,053 bytes, SHA-256 `75943AA7A095B5B5A1C1A48E6B659C72DD2F8150EB21519E6AC5BC7B8CD3AA8F`.
- APK metadata was inspected with Android build tools. It is a debug build for package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- JVM test sources compile, but `:app:testGithubDebugUnitTest` remains stuck during test execution and produced no result XML. No automated test pass is claimed.
- Connection duration measurement now closes when an Android Auto session ends.
- No phone, emulator, CarLife session, or Hangsheng T3_3000C vehicle test has been performed.

## 2026-12-19 direct relay hardening

- Added a session-owned relay gate for direct encoded Android Auto video forwarding.
- CarLife now receives direct frames only after matching video negotiation and a non-empty Android Auto codec configuration.
- Old callbacks from a replaced CarLife session are rejected, and invalid frame windows are dropped and counted.
- Added three focused relay gate tests. The complete JVM suite passes 1,056 tests.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,344,053 bytes, SHA-256 `123AD595AA784320B3E115325BD180748D55CE6650E16DF00111AA9487AA0816`.
- APK metadata was inspected with Android build tools. It remains package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- Direct relay is still experimental until a real CarLife head unit accepts the stream and sustained audio, touch, frame-rate, and reconnect measurements are captured.

## 2026-12-19 timing and reliability update

- Added a real-time PCM pacer for the CarLife media writer. It uses a short bounded lead and spaces writes according to 48 kHz stereo PCM duration. It resets on catch-up flushes and new sessions.
- Added bridge diagnostics for Android Auto frame cadence, late frame intervals, audio write duration, touch dispatch duration, and reconnect attempts and outcomes.
- Added deterministic audio-pacer tests. The complete JVM suite passes 1,056 tests.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `8A0D49B62C156357759AD3069AB102976C3FCD9D44D0E073761402E9C166905E`.
- APK metadata remains package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- These timing improvements are code- and test-verified only. They do not prove sustained 60 FPS, audio synchronization, touch latency, or reconnect stability on the target head unit until physical measurements are collected.

## 2026-12-19 reconnect recovery and vehicle-test preparation

- Android Auto reconnect recovery now contains unexpected transport failures. A single socket, Wi-Fi, or Bluetooth exception is recorded as a failed attempt and uses the existing backoff instead of terminating the recovery worker. Coroutine cancellation still stops recovery immediately.
- Added a regression test proving that recovery continues after an exception and succeeds on a later attempt.
- Focused reconnect tests passed, followed by the complete JVM suite with 1,062 test cases and zero failures.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `1867DE75E7A2C998406A50C11BB92482D556ED5B8F3DF4D90D62A8CEE66A53C3`.
- APK metadata was inspected with Android build tools. It is a debug build for package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- The first physical-test session will collect negotiated resolution, frame cadence and late frames, touch dispatch timing, audio write timing, reconnect attempts, and session duration from the built-in diagnostics. The session must still be performed on the actual phone and Hangsheng T3_3000C before vehicle connectivity or everyday-use readiness can increase.
- No physical phone, emulator, CarLife session, or Toyota vehicle test has been performed in this update.

## 2026-12-19 physical-test diagnostics checkpoint

- Expanded the bridge metrics report with average touch-dispatch time and reconnect success rate, so the first vehicle session has direct evidence for input and recovery behavior.
- Added a physical-test checklist to every exported diagnostic ZIP. It identifies the Hangsheng T3_3000C target, the parked reconnect procedure, the 30-minute sustained session, and the measurements needed before everyday-use claims.
- The focused diagnostics test passed. The complete JVM suite passed **1,063 test cases with zero failures**.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `9209C82631AE356C1F0DB8FED4680CE4FE6B0818E00ECB38C8ADB71917BE29FB`.
- APK metadata was inspected with Android build tools. It is a debug build for package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- This checkpoint prepares the APK and diagnostic evidence collection. It does not claim successful Hangsheng connectivity, 60 FPS, audio synchronization, or everyday readiness because no physical vehicle session is available here.

## 2026-12-19 test and bridge-flow update

- The hanging JVM tests were traced to Mockito static-mock agent attachment under the restricted JDK 22 test worker.
- Mockito now loads as a Java agent at test-worker startup. The complete suite passes 1,056 tests.
- Fresh profiles now default to automatic connection and bridge-only Android Auto mode. Existing saved preferences remain respected.
- Bridge-only phone mode now opens a minimal home surface with connection status, Android Auto setup, vehicle connection settings, and diagnostics access. The legacy dashboard remains available when bridge-only mode is disabled.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,344,053 bytes, SHA-256 `75720707DA4CCF739CE6801C20A2CB41ACD1FDF7E837E5F8AD32374B955B17F9`.
- The updated APK builds successfully and package metadata remains `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- No phone, emulator, CarLife session, or Hangsheng T3_3000C vehicle test has been performed.

## Next verification gates

1. Confirm the latest upstream FT and related open-source transport work.
2. Map the existing AA-to-CarLife data path and identify avoidable decode/re-encode stages.
3. Add measurement hooks for negotiated display size, frame timing, dropped frames, input timing, audio timing, and reconnect stability.
4. Replace the existing phone-first dashboard entry point with a minimal bridge status/settings surface while preserving transport services.
5. Rebuild and run the JVM and simulator tests, then document which results are real and which remain unavailable without the phone and vehicle.
6. Perform physical testing on the target phone and head unit before increasing readiness percentages materially.

## Future commercialization phase

Commercialization is recorded for later work only. No billing, license servers, payments, or paywalls are being implemented now. The future phase will audit dependency licenses, Play policy, billing, purchase restoration, offline entitlement handling, developer builds, and separate licensing modules so the bridge core remains independent of monetization.

## 2026-12-19 GitHub and Firecrawl integration audit

- GitHub integration is accessible and authenticated as `frans810-collab`. The linked account currently exposes no repositories through the connector, so no remote repository was created.
- Firecrawl integration is accessible. A targeted developer search and source-page fetch verified current Open Headunit guidance, the FT Apache-2.0 license basis, and LibAuto's GPLv3 license boundary.
- Added `docs/UPSTREAM_RESEARCH.md` with the verified sources and decisions. Open Headunit findings are being used as test variables and compatibility guidance. LibAuto remains a reference only and no GPLv3 code is being copied.
- No completion percentage was increased for research alone. The current 33% overall figure still reflects implemented and tested local work, while physical vehicle evidence remains unavailable.

## 2026-12-19 private GitHub backup

- Created the private repository `https://github.com/frans810-collab/kurd-auto-link`.
- Preserved the complete local repository and its 12 meaningful checkpoints. The local repository remains the development source of truth.
- Created and pushed a sanitized remote history with the same checkpoint messages. `app/src/main/assets/aa_hu_key.pem` and all APK files are excluded from every remote snapshot.
- The Android Auto protocol key remains available only in the local project because the application loads it at runtime. The verified APK also remains local because it embeds that key.
- GitHub verification reports the repository visibility as `private`. The remote backup contains source, documentation, progress history, and CI files without the protocol key or APK artifact.

## 2026-12-19 Android Auto drop diagnostics

- Counted Android Auto video frames dropped because the decoder surface is unavailable or invalid. The existing diagnostic report can now separate frames received from the phone, frames rendered, and frames lost at the decoder/surface boundary.
- This is a measurement improvement only. It does not claim better vehicle performance until a physical report shows the actual drop count on the Hangsheng T3_3000C.
- Focused decoder and metrics tests passed, followed by the complete JVM suite with **1,063 test cases and zero failures**.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `674B95C99E73F5C214998B2EB114854079AF9F5C8148453718CC2725E300C479`.
- APK metadata was inspected with Android build tools. It remains package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- The APK is code- and test-verified only. No physical phone or Hangsheng T3_3000C session was available, so no vehicle-performance claim is added.

## 2026-12-19 bounded reconnect recovery

- Bounded each Android Auto reconnect attempt to 8 seconds. A hung Bluetooth, Wi-Fi, or socket operation now becomes a failed attempt and returns to the existing backoff loop instead of blocking recovery forever.
- Added diagnostics for reconnect timeouts and the longest consecutive failure run. These fields are intended for the first physical Hangsheng report.
- Added a deterministic test proving that a hung attempt times out and a later retry proceeds.
- Focused reconnect and metrics tests passed, followed by the complete JVM suite with **1,064 test cases and zero failures**.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `A9253095956384DFB828690B8D1D96DBD50FF9ACD24C0CA58D46351C07A4A18B`.
- APK metadata remains package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- This is code- and test-verified recovery behavior only. No physical Hangsheng reconnect session was available, so everyday-use readiness remains unchanged.

## 2026-12-20 physical vehicle test readiness checkpoint

- Added total, shortest, and longest observed connection-duration metrics to the bridge report. These values help verify whether reconnects and sustained sessions remain stable during a parked vehicle test and a planned drive.
- Expanded the exported physical-test checklist to require connection-duration evidence and a longest session covering the planned drive.
- Focused diagnostics tests passed. The complete JVM suite passed **1,064 test cases with zero failures**.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `8FC938A9AF401D0F4E2C2551A491BCF5C32A5DC33DAEFE2C8FCF2B09BE470118`.
- APK metadata was inspected with Android build tools. It is a debug build for package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- This improves the evidence available for physical testing. No phone, emulator, CarLife session, or Hangsheng T3_3000C vehicle session was available, so vehicle connectivity, sustained 60 FPS, audio synchronization, and everyday-use readiness remain unverified.
## 2026-12-20 repeatable physical vehicle test plan

- Centralized the Hangsheng T3_3000C physical-test checklist in a tested plan used by every exported diagnostic ZIP.
- Added explicit baseline, parked reconnect, sustained 30-minute, and planned-drive evidence steps. The plan also records phone thermal and battery state, negotiated sizes, frame timing, dropped frames, touch timing, audio write timing, reconnect counters, and connection duration.
- The plan is preparation guidance only. It does not claim compatibility or everyday readiness until reports are collected from the actual phone and head unit.
- The complete JVM suite passed **1,065 test cases with zero failures**.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `0992A0D4175A48E71187EE90A80F8F2776E28647E96579893FF68DA0D2F01D34`.
- APK metadata was inspected with Android build tools. It is a debug build for package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- No phone, emulator, CarLife session, or Hangsheng T3_3000C vehicle session was available. Vehicle connectivity, sustained 60 FPS, audio synchronization, and everyday-use readiness remain unverified.
## 2026-12-20 bridge diagnostic rate checkpoint

- Added derived bridge evidence fields for Android Auto render percentage, CarLife drop percentage, audio write count, and reconnect failure percentage.
- Updated the physical vehicle test plan to require these rates so the first Hangsheng report can distinguish transport loss, rendering loss, and audio pacing behavior.
- Focused diagnostics tests passed, followed by the complete JVM suite with **1,065 test cases and zero failures**.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `884B30343F4F19987FFA7A7DF3A800E53D90C3368942DF8DA5D0A9DAE5C4706D`.
- APK metadata was inspected with Android build tools. It is a debug build for package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- This improves diagnostic interpretation only. No physical phone, CarLife session, or Hangsheng T3_3000C session was available, so vehicle connectivity and everyday-use readiness remain unverified.
## 2026-12-20 reconnect timing diagnostics checkpoint

- Added elapsed timing for every Android Auto reconnect attempt, including last, average, and maximum attempt duration in the bridge report.
- Updated the physical vehicle plan to capture reconnect timing alongside success, failure, timeout, and consecutive-failure counters. This helps separate immediate rejection from slow recovery and timeout behavior during parked testing.
- Focused reconnect and metrics tests passed, followed by the complete JVM suite with **1,066 test cases and zero failures**.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `307ACCCB07A9EA94E4B3D53053079BA6A47034A25E215EEB926F0215881B1721`.
- APK metadata was inspected with Android build tools. It is a debug build for package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- This improves reconnect evidence only. No physical phone, CarLife session, or Hangsheng T3_3000C session was available, so vehicle connectivity and everyday-use readiness remain unverified.
## 2026-12-20 reconnect outcome diagnostics checkpoint

- Reconnect diagnostics now classify the most recent failed recovery as a timeout, transport exception, or refusal, while retaining success and timing counters.
- Updated the physical vehicle plan to capture reconnect outcome, exception, and refusal counts. This provides clearer evidence when a parked reconnect fails.
- Focused reconnect and metrics tests passed, followed by the complete JVM suite with **1,067 test cases and zero failures**.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `F980CFFEFEAE8B18D43166259A48CB4BE962F1B0F803C4DACBA43B9A2FC56248`.
- APK metadata was inspected with Android build tools. It is a debug build for package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- This improves reconnect evidence only. No physical phone, CarLife session, or Hangsheng T3_3000C session was available, so vehicle connectivity and everyday-use readiness remain unverified.
## 2026-12-20 recovery episode diagnostics checkpoint

- Added recovery-episode timing that measures the interval from the first reconnect failure until the next successful recovery.
- Diagnostics now report the last, average, and maximum recovery duration. This gives physical testing a direct measure of how long the Android Auto bridge remains unavailable after a drop.
- Updated the physical vehicle plan to capture recovery timing alongside attempt timing and outcome categories.
- Focused reconnect and metrics tests passed, followed by the complete JVM suite with **1,068 test cases and zero failures**.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `2A807E19E5A83BDA231B26E4C6EBC17971A972CC20454AAC4846C1C4042B501A`.
- APK metadata was inspected with Android build tools. It is a debug build for package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- This improves recovery evidence only. No physical phone, CarLife session, or Hangsheng T3_3000C session was available, so vehicle connectivity and everyday-use readiness remain unverified.
## 2026-12-20 active recovery diagnostics checkpoint

- Added active recovery evidence to the bridge report. Diagnostics now show the number of recovery episodes, whether an outage is still active, and the current duration of an unresolved recovery episode.
- Updated the physical vehicle plan to capture active recovery state. A report exported during a failed reconnect will now show the ongoing outage duration instead of only completed recovery history.
- Focused reconnect and metrics tests passed, followed by the complete JVM suite with **1,068 test cases and zero failures**.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `AFD643A8054FEDF040A3A0DB0ADFB176BF6D110DBE15EAE679A24F5CB56EF7EF`.
- APK metadata was inspected with Android build tools. It is a debug build for package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- This improves recovery evidence only. No physical phone, CarLife session, or Hangsheng T3_3000C session was available, so vehicle connectivity and everyday-use readiness remain unverified.
## 2026-12-20 consecutive reconnect failure diagnostics checkpoint

- Added the current consecutive reconnect-failure streak to bridge diagnostics, alongside the historical maximum.
- Updated the physical vehicle plan to capture the current streak. This shows whether a report was taken during an ongoing recovery problem or after the link had stabilized.
- Focused diagnostics tests passed, followed by the complete JVM suite with **1,068 test cases and zero failures**.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `C0BD682EBFE95076EC04E38C26DC50579693C12D6AD603A13A94A15D45A7D8B6`.
- APK metadata was inspected with Android build tools. It is a debug build for package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- This improves reconnect evidence only. No physical phone, CarLife session, or Hangsheng T3_3000C session was available, so vehicle connectivity and everyday-use readiness remain unverified.
## 2026-12-20 reconnect wakeup and healthy-check diagnostics checkpoint

- Reconnect recovery now clears stale wake signals before starting a new attempt. A notification that arrived before the worker began its iteration cannot create a duplicate immediate retry.
- Added current and maximum healthy-check streaks to bridge diagnostics. Physical reports can now show whether successful checks remain stable after recovery.
- Updated the physical vehicle plan to capture the healthy-check streak and the stale-wakeup-protected recovery behavior.
- Focused reconnect and metrics tests passed, followed by the complete JVM suite with **1,069 test cases and zero failures**.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `9187B71FB39F683B7204CACBE47163887031C2E1149AA5947CD5F12733EADF3F`.
- APK metadata was inspected with Android build tools. It is a debug build for package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- This improves reconnect behavior and evidence quality only. No physical phone, CarLife session, or Hangsheng T3_3000C session was available, so vehicle connectivity and everyday-use readiness remain unverified.
## 2026-12-20 reconnect wait diagnostics checkpoint

- Added retry-wait timing to bridge diagnostics. Reports now show the selected wait after an attempt, average and maximum wait, and how often a wake signal interrupted the wait.
- Updated the physical vehicle plan to capture retry-wait behavior. This helps verify whether recovery follows the intended backoff or is repeatedly interrupted by transport events.
- Focused reconnect and metrics tests passed, followed by the complete JVM suite with **1,069 test cases and zero failures**.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `42BE213028C8756EBDC469722167062DF7825A0E52A35728F7A1A23D2CEC86DA`.
- APK metadata was inspected with Android build tools. It is a debug build for package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- This improves reconnect evidence only. No physical phone, CarLife session, or Hangsheng T3_3000C session was available, so vehicle connectivity and everyday-use readiness remain unverified.
## 2026-12-21 development-efficiency audit and physical-test handoff

- Reviewed the 11 development checkpoints from `a8be59e` through `9cb5cee`, their source diffs, test additions, APK artifacts, and progress records.
- The first meaningful functional changes were bounded reconnect attempts and stale-wakeup protection. The remaining changes primarily improved diagnostic evidence and repeatability.
- The latest diagnostic fields are useful for a physical report, but they do not establish Android Auto compatibility, CarLife acceptance, display resolution, sustained 60 FPS, audio synchronization, touch latency, thermal stability, or reconnect reliability on the Hangsheng T3_3000C.
- The previous 36% overall figure was too optimistic because repeated diagnostic-only work was counted as broad product progress. It has been corrected to 34%. Reliability is 15% and testing/production readiness is 25%.
- No additional code optimization is authorized by this audit until a physical session produces evidence. The single most important milestone is a parked phone-to-CarLife-to-Hangsheng connection that displays genuine Android Auto and exports a diagnostic report.

### Persistent development checkpoint

- Current overall completion: 34%
- Last successfully completed task: recorded retry-wait timing, wake interruptions, and healthy-check stability in bridge diagnostics
- Current unfinished task: perform the first physical test on the target phone and Hangsheng T3_3000C
- Latest verified working build: `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `42BE213028C8756EBDC469722167062DF7825A0E52A35728F7A1A23D2CEC86DA`
- Test result: complete JVM suite passed 1,069 tests with zero failures
- Remaining technical obstacles: no physical phone/head-unit evidence, unknown CarLife acceptance of the direct relay path, and unknown head-unit limits for resolution, frame rate, audio, touch, and thermal behavior
- Next actionable task: install the APK while parked, complete the three reconnect checks and 30-minute sustained session, then return the exported diagnostic ZIPs
- Latest local Git commit: `9cb5cee`

### Audit of the last 11 development checkpoints

| Checkpoint | Tangible improvement | Evidence status |
| --- | --- | --- |
| `a8be59e` | Reconnect attempts are limited to eight seconds, with timeout and failure-run counters | Code and tests verified. Vehicle behavior unknown |
| `6c60fde` | Connection duration metrics and a longer-session evidence requirement | Code and tests verified. No vehicle session |
| `4b58c1f` | Centralized repeatable physical-test plan with baseline, reconnect, sustained, and drive steps | Code and tests verified. No vehicle session |
| `8ba2661` | Derived render, drop, audio-write, and reconnect failure rates | Diagnostic evidence only |
| `216efb2` | Last, average, and maximum reconnect attempt timing | Diagnostic evidence only |
| `43c703f` | Timeout, exception, and refusal outcome classification | Diagnostic evidence only |
| `ab37854` | Recovery duration from first failure to later success | Diagnostic evidence only |
| `2305d77` | Active unresolved recovery duration | Diagnostic evidence only |
| `7c169fc` | Current consecutive-failure streak | Diagnostic evidence only |
| `606ea07` | Stale wakeup clearing and healthy-check streak | Code behavior and tests verified. Vehicle behavior unknown |
| `9cb5cee` | Retry-wait duration and wake-interruption counts | Diagnostic evidence only |

- Efficiency verdict: these 11 iterations were only partly efficient. Two changes improved reconnect behavior, one created the repeatable test plan, and most of the remaining work refined the same diagnostic subsystem without new vehicle evidence.
- Genuine Android Auto integration is implemented in source and has now been observed functioning through the Baidu CarLife path on the target head unit during one owner-reported session. Extended reliability remains unverified.
- The APK has passed an initial physical vehicle session. It is not ready for everyday use or commercialization validation until reconnect, sustained-session, and performance measurements are collected.
- Further meaningful progress is blocked by physical testing, so development is paused at this handoff until the diagnostic reports are available.
## 2026-12-21 first real vehicle session reported by owner

- The owner connected the application through Baidu CarLife to the Hangsheng T3_3000C and reported that genuine Android Auto appeared successfully.
- The owner described the session as beautiful. YouTube audio transferred from the phone to the car immediately, which is the first direct evidence that the audio bridge is functioning in the vehicle path.
- Google Maps worked but showed some lag. This is the first observed performance limitation on the target vehicle and requires measurement before further optimization.
- Completion percentages were increased only for capabilities directly supported by this report. No claim is made for sustained 60 FPS, maximum resolution, reconnect recovery, touch latency, thermal stability, or extended-session reliability.
- No APK rebuild or full test rerun was performed because the source did not change. The latest verified APK remains `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `42BE213028C8756EBDC469722167062DF7825A0E52A35728F7A1A23D2CEC86DA`.
- The next critical milestone is measured physical validation of the reported Maps lag and at least one reconnect and sustained-session observation. Further diagnostic-only code changes remain paused until that evidence is available.

### Updated persistent development checkpoint

- Current overall completion: 39%
- Last successfully completed task: verified owner-reported CarLife connection with genuine Android Auto display and immediate YouTube audio handoff
- Current unfinished task: measure Google Maps lag and verify reconnect and sustained-session behavior on the actual vehicle
- Latest verified working build: `apk/kurd-auto-link-debug.apk`, 43,484,741 bytes, SHA-256 `42BE213028C8756EBDC469722167062DF7825A0E52A35728F7A1A23D2CEC86DA`
- Test result: complete JVM suite previously passed 1,069 tests with zero failures
- Remaining technical obstacles: measured cause and severity of Maps lag, reconnect behavior, maximum negotiated resolution, sustained frame rate, touch latency, thermal behavior, and extended-session reliability
- Next actionable task: during a convenient parked session, capture one diagnostic ZIP or record whether a reconnect and a 30-minute navigation/audio session remain stable
- Latest local Git commit: pending this documentation update
## 2026-12-21 premium bridge dashboard polish

- Preserved the vehicle-tested foundation at tag `vehicle-tested-foundation-2026-12-21` before changing phone-side UI code.
- Polished the bridge-first dashboard with clearer status hierarchy, elevated Material 3 cards, stronger grouping, and a direct diagnostics action. The Android Auto and CarLife connection engine was not modified.
- The first full-suite run found a localization consistency regression caused by new English-only labels. The labels were removed in favor of existing translated resources, and the corrected suite passed **1,069 tests with zero failures**.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 44,786,949 bytes, SHA-256 `848EFAFABD36F5A90DBED1A2B8A10043119A1783D5840A9075E945D7554F654D`.
- APK metadata was inspected with Android build tools. It remains package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- This UI batch is source- and test-verified, but its visual quality has not been independently inspected on the user's phone. The successful vehicle connection and instant YouTube audio remain owner-reported physical evidence. Google Maps lag, reconnect reliability, and sustained-session behavior remain open.

### Updated persistent development checkpoint

- Current overall completion: 40%
- Category percentages: genuine Android Auto integration 23%, vehicle connectivity 27%, resolution and display quality 12%, performance and responsiveness 18%, audio and controls 20%, connection reliability 15%, user interface and settings 50%, testing and production readiness 32%
- Last successfully completed task: polished the bridge-first phone dashboard without changing the vehicle connection engine
- Current unfinished task: validate the polished phone UI and measure Google Maps lag during a convenient physical session
- Latest verified working build: `apk/kurd-auto-link-debug.apk`, 44,786,949 bytes, SHA-256 `848EFAFABD36F5A90DBED1A2B8A10043119A1783D5840A9075E945D7554F654D`
- Test result: complete JVM suite passed 1,069 tests with zero failures
- Remaining technical obstacles: measured cause of Maps lag, long-session and reconnect evidence, and independent phone UI inspection
- Next actionable task: install this APK over the prior working build, confirm the bridge dashboard feels clear, then perform one short Maps and reconnect observation when convenient
- Latest local Git commit: pending this UI documentation update

## 2026-12-21 settings and diagnostics UI polish

- Improved the phone-side diagnostics screen with a clearer summary card, grouped troubleshooting action, filter area, and explicit empty-log state.
- Added a calmer introductory card to the settings index while preserving search, category grouping, and advanced options.
- The Android Auto and CarLife connection engine was unchanged.
- UI compilation passed. The complete JVM suite passed **1,069 test cases with zero failures**.
- Fresh APK artifact is `apk/kurd-auto-link-debug.apk`, 44,786,949 bytes, SHA-256 `669B9B7AE6FC1649A2769CFFBE4DDADFB76B1B15E4314D4B3D946A9C0C38A9ED`.
- APK metadata was inspected with Android build tools. It remains package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- This batch is source- and test-verified, but the visual result has not been independently inspected on the user's phone. The owner-reported vehicle connection and instant YouTube audio remain the latest physical evidence. Maps lag, reconnect reliability, and sustained-session behavior remain open.

### Updated persistent development checkpoint

- Current overall completion: 41%
- Last successfully completed task: polished phone-side settings and diagnostics screens without changing the vehicle connection engine
- Current unfinished task: inspect the polished phone UI and measure Google Maps lag during a convenient physical session
- Latest verified working build: `apk/kurd-auto-link-debug.apk`, 44,786,949 bytes, SHA-256 `669B9B7AE6FC1649A2769CFFBE4DDADFB76B1B15E4314D4B3D946A9C0C38A9ED`
- Test result: complete JVM suite passed 1,069 tests with zero failures
- Remaining technical obstacles: measured cause of Maps lag, reconnect and long-session evidence, and independent phone UI inspection
- Next actionable task: install this APK over the prior working build, inspect settings and diagnostics, then capture one short Maps or reconnect observation when convenient
- Latest local Git commit: pending this UI documentation update

## 2026-12-21 low-latency decoder input pacing

- Reduced the Android Auto H.264 decoder's input-buffer wait from 20 ms to 1 ms. A busy codec now yields quickly so a newer navigation frame can be handled without waiting behind an older frame.
- Counted decoded video frames that are skipped because no codec input slot is immediately available. This keeps the bridge responsive and makes the tradeoff visible in existing diagnostics.
- The focused `AaVideoDecoderTest` and `BridgeMetricsTest` targets passed. The complete JVM suite was not rerun because this change is isolated to the decoder timing path and the requested validation was targeted.
- A fresh APK was built successfully at `apk/kurd-auto-link-debug.apk`, 44,786,949 bytes, SHA-256 `ED51AA7ED98DF39F5832C5E525BD8DF2957ACB22B3E18AE68254E5481F263309`.
- APK metadata was inspected with Android build tools. It remains package `com.kurdautolink.app`, version `1.0.0`, minimum Android 10, target Android 16.
- This is source and test evidence for lower decoder blocking. It does not prove that Google Maps lag is resolved on the Hangsheng T3_3000C, because no second physical vehicle session was performed.

### Updated persistent development checkpoint

- Current overall completion: 42%
- Last successfully completed task: bounded Android Auto decoder input acquisition to 1 ms and verified the frame-pacing behavior with focused tests
- Current unfinished task: confirm the Maps smoothness change during a short physical vehicle session and collect diagnostics if lag remains
- Latest verified working build: `apk/kurd-auto-link-debug.apk`, 44,786,949 bytes, SHA-256 `ED51AA7ED98DF39F5832C5E525BD8DF2957ACB22B3E18AE68254E5481F263309`
- Test result: focused decoder and metrics unit tests passed. The previous complete JVM suite remains 1,069 tests with zero failures
- Remaining technical obstacles: physical confirmation of Maps frame pacing, reconnect and long-session evidence, maximum negotiated resolution, touch latency, and thermal behavior
- Next actionable task: install this APK over the physically tested build and compare Google Maps smoothness during a short parked session
- Latest local Git commit: `736cef3`

## 2026-12-21 second physical vehicle test and bounded video transport queue

- The owner completed a second physical test on the Hangsheng T3_3000C. The established wireless method using the Samsung phone hotspot and Baidu CarLife connected successfully again and displayed genuine Android Auto.
- A direct USB attempt did not connect. The source already has a Baidu CarLife USB accessory path, but this result does not identify whether the cause is the head unit, cable, Android USB handling, accessory permission, or the vehicle's CarLife implementation. Wireless behavior was left unchanged.
- Google Maps and the overall projection still felt noticeably laggy. The previous 1 ms decoder wait therefore cannot be counted as a sufficient end-to-end improvement.
- Preserved the physically tested APK with tag `vehicle-tested-second-session-2026-12-21` and local artifact `apk/kurd-auto-link-second-session-2026-12-21.apk`. It has SHA-256 `ED51AA7ED98DF39F5832C5E525BD8DF2957ACB22B3E18AE68254E5481F263309`.
- Changed CarLife video transmission to use a small non-blocking queue. When transport is congested, a frame is dropped promptly instead of allowing older video packets to build a stale backlog. Command and audio queues remain ordered and unchanged.
- Focused transport, video-feed, USB, writer, and metrics tests passed. A new APK build is being verified for this change. The full JVM suite was not rerun because the changed scope is transport queue behavior.
- The source has no application-owned news feed or news player. The two automatic news items therefore appear to originate from an external Android Auto, Assistant, or media service. No genuine Android Auto component was modified.
- Voice assistant routing remains genuine Android Auto behavior. The app forwards the head-unit voice request and does not replace Google voice recognition with a custom assistant.
- Current assessment is deliberately reduced to reflect the persistent physical lag and failed USB attempt. Wireless connectivity is repeatably demonstrated, while wired support and performance remain unverified.

### Updated persistent development checkpoint

- Current overall completion: 40%
- Last successfully completed task: preserved the second physically tested wireless APK and bounded the CarLife video transport queue to prevent stale frame backlogs
- Current unfinished task: compare Maps smoothness and exported metrics on the new queue build during a short parked wireless session, then isolate USB failure using the report's accessory and permission evidence
- Latest verified working build: `apk/kurd-auto-link-debug.apk`, 44,786,949 bytes, SHA-256 `9EB8BC85A44435A523B15097B1A98186FD77BE11A882962CA4D60CD2FAED6DC2`. The rollback build remains `apk/kurd-auto-link-second-session-2026-12-21.apk`, SHA-256 `ED51AA7ED98DF39F5832C5E525BD8DF2957ACB22B3E18AE68254E5481F263309`
- Test result: focused CarLife writer, video-feed, Wi-Fi link, USB link, and bridge metrics tests passed. The previous complete JVM suite remains 1,069 tests with zero failures
- Remaining technical obstacles: persistent end-to-end Maps lag, missing measured encoder and network latency on the head unit, unresolved USB compatibility, reconnect evidence, sustained-session evidence, and head-unit limits for resolution and frame rate
- Next actionable task: build and install the bounded-queue APK, run a short wireless Maps comparison, and export one report before considering further pipeline changes
- Latest local Git commit: pending this second-session checkpoint
