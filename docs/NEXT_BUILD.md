# Next AEPro build — pending batch
Date: 2026-12-30

## Approved, staged locally
- Restore the original amber volume knob launcher icon, including the round and themed variants. Use the existing asset and inset from RC17 (before commit 42ff457), byte-for-byte. Keep the headphone notification/quick-settings and in-app branding as they are.
- Cumulative baseline: a49303523f3cfffc5166e0f315c71ddbd2e4bc01 (RC19 build 129 plus subsequent release documentation).

## Reported, awaiting reproduction / additional owner direction
- Podcasts stopping after a while in the background. Need to distinguish session paused while notification persists from service termination.
- No other product changes approved in this batch yet.

## Verification / packaging
- Compare the adaptive launcher definitions to RC17 and check all referenced drawables exist; assert the knob bitmap, inset, monochrome vector, and background are identical to RC17. Assert manifest, tile, headphone resources, store art and all source code remain identical to RC19 baseline.
- On the next authorized build, verify actual manifest and icon resource packaging and standard/round/themed icon appearance on Samsung launcher.
- Owner said to save changes for the next build. Do not dispatch a build, publish or upload until separately authorized.

## Dec 30 evening follow-up
The owner authorized a separate Soundstage test build 130 with the restored launcher.
See [Virtual Soundstage](VIRTUAL_SOUNDSTAGE.md) for the implementation and acceptance checks.
The production/closed-test RC19 baseline and Play track remain unchanged.

## Dec 31 — approved Player mode order
- In the single shared mode row (portrait and landscape), the order is Playlist, Folders, Radio, Web, Podcasts, Settings. Keep each existing icon, ID, action, stored preference, dimensions and position-preserving navigation unchanged. Only the presentation order of the final two cells changes.
- Verified 8,584 Player geometry/source checks, including exact label/icon/ID order and smoke-test sequence; Python smoke harness compiles. Device verification: tap all six buttons in each orientation; Settings is rightmost and Podcasts remains the preceding independent destination.
- Source fix only, based on signed Soundstage build 130. No new build, release or Play upload yet.

Owner authorized build 131 on Dec 31. Package the exact cumulative Soundstage branch, retaining build 130 features; no public release or Play upload authorized.
