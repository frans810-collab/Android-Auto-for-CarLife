# Project progress

## Current direction

The product goal is a background connection bridge that carries genuine Android Auto through the vehicle's existing Baidu CarLife path. The phone UI is being reduced to connection status, diagnostics, and settings. Custom car-launcher and phone-screen-mirroring features are out of scope for the core experience.

## Baseline recorded on 2026-12-18

- A dated backup was created at `outputs/kurd-auto-link-backup-2026-12-18.zip`.
- Git was initialized in this project with baseline commit `49257fb`.
- The existing source contains Android Auto head-unit server code, CarLife transport code, experimental ICCOA code, media and microphone paths, input handling, diagnostics, and 141 JVM test source files.
- A debug APK had already compiled, but no physical phone or Hangsheng T3_3000C session has been verified.
- The existing project is derived from the Apache-2.0 FT implementation. Attribution and license files are retained.

## Weighted completion snapshot

These percentages measure verified work toward the new product goal. Source volume and placeholder code do not count as completed work.

- Overall project completion: 20%
- Genuine Android Auto integration: 10%
- Vehicle connectivity: 12%
- Resolution and display quality: 10%
- Performance and responsiveness: 8%
- Audio and controls: 10%
- Connection reliability: 5%
- User interface and settings: 25%
- Testing and production readiness: 8%

## Next verification gates

1. Confirm the latest upstream FT and related open-source transport work.
2. Map the existing AA-to-CarLife data path and identify avoidable decode/re-encode stages.
3. Add measurement hooks for negotiated display size, frame timing, dropped frames, input timing, audio timing, and reconnect stability.
4. Replace the existing phone-first dashboard entry point with a minimal bridge status/settings surface while preserving transport services.
5. Rebuild and run the JVM and simulator tests, then document which results are real and which remain unavailable without the phone and vehicle.
6. Perform physical testing on the target phone and head unit before increasing readiness percentages materially.

## Future commercialization phase

Commercialization is recorded for later work only. No billing, license servers, payments, or paywalls are being implemented now. The future phase will audit dependency licenses, Play policy, billing, purchase restoration, offline entitlement handling, developer builds, and separate licensing modules so the bridge core remains independent of monetization.
