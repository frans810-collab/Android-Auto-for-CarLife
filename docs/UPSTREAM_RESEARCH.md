# Upstream research record

This file records only findings that were checked against the upstream project pages. It is a technical reference for the bridge and does not grant permission to copy code or trademarks.

## FT

- Repository: [OneAboveAll1964/ft-app](https://github.com/OneAboveAll1964/ft-app)
- The upstream README describes FT as a Baidu CarLife and experimental ICCOA phone-side transport that can carry Android Auto, audio, microphone, touch, and vehicle controls.
- The upstream project states that it is released under Apache License 2.0 and requires retaining the NOTICE file, crediting OneAboveAll1964, and describing changes.
- Our local project retains the Apache license, NOTICE, and attribution. Our package identity, bridge-first direction, diagnostics, and changes remain separate.

## Open Headunit

- Repository: [andreknieriem/open-headunit](https://github.com/andreknieriem/open-headunit)
- Its current documentation lists native Wi-Fi Direct, head-unit-server, and wired connection paths. It also reports that Android Auto 17.4 and newer can prevent some legacy wireless startup triggers.
- Its troubleshooting guide says Android Auto may intentionally reduce idle projection to 30 FPS for power saving and increase the rate during interaction. A 60 FPS requirement must therefore be measured during active use and reported with the phone and head-unit conditions.
- Its documented wireless recovery advice includes disabling Wi-Fi assistant or network switching, checking battery restrictions, and clearing stale Android Auto car profiles. These are test variables for the Hangsheng session, not software guarantees.
- Its documented decoder advice reinforces keeping H.264 fallback evidence when a device has H.265 decoder problems.

## LibAuto

- Repository: [stf-ftw/LibAuto](https://github.com/stf-ftw/LibAuto)
- LibAuto is relevant as a reference for Android Auto projection, USB transport, fullscreen rendering, touch, audio, and resolution handling.
- The repository states that its project code is GPLv3. It is therefore a research reference only. No LibAuto source, native component, or GPL dependency is being copied into Kurd Auto Link.

## Decisions from the research

1. Keep the existing FT-derived CarLife transport and direct-relay work as the implementation base.
2. Continue measuring active frame cadence separately from idle cadence. Do not advertise sustained 60 FPS from a counter alone.
3. Preserve H.264 fallback and capture decoder details in the exported physical-test report.
4. Treat Android Auto version, Wi-Fi handoff, battery restrictions, Bluetooth media routing, and stale pairing profiles as explicit physical-test variables.
5. Do not import LibAuto code because its GPLv3 license would require a separate commercialization decision and could conflict with the current Apache-based distribution plan.

## Verification date

The sources above were searched and fetched through the connected Firecrawl integration during the current development session. The GitHub connector was also checked and currently shows no repositories for the authenticated account.
