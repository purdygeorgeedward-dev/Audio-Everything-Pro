# Restore pre-119 master knob behavior (December 27, 2026)

Owner-approved scope: restore the smooth feedback and gain compensation from build 118, removed in build 119. Owner explicitly directed restoration and no further unilateral feature changes. Do not dispatch a build or publish a release without separate owner direction.

## Exact source changes

- `VolumeKnobView.java`: continuous requested rotation is rendered on each finger movement again, before the system callback. Accepted system/compensated state is shown upon release.
- `ProPages.java`: reconnect the unchanged build-118 `EqStore.knobTrimDb` and `EqEngine.setVolumeTrimDb` gain law (−48 to +12 dB) for media volume requests that the Android stream did not retain. Explicit mute clears trim; actual observed index/range changes release compensation. Calls retain build-119 active-stream routing and do not modify media EQ gain. Keep the existing system volume/control watch.
- `VolumeControlPolicy.java`: small, testable state object to retain the compensated knob position only while the observed media index and range match. Existing player source routing, gain, index and mute methods unchanged.
- `tests/VolumeControlPolicyTests.java`: state and regression wiring checks for smooth rotation, media trim and external volume/mute changes.

Gain compensation uses the original estimated dB difference between requested and retained Android integer steps, not an OEM fine-index API. The original graphical feel is restored during the gesture; the actual Samsung Sound Assistant finer audible steps are not implemented or claimed. No change to safety settings, device privileges, EQ preset/boost controls, audio-engine modes, media sessions, player layout or approved art.

## Verification

Using Java 21 compiler locally, the target volume harness passed **449 checks** (including the old 431); the unchanged external media (34), spectrum display (19) and external-session (38) harnesses all passed with the exact changed source copies. Total 540 checks. The pre-existing gain math and DSP implementation are left byte-for-byte unchanged, as are player slider/mute, analyzer, routing and graphics files. No Android build or Galaxy device verification of this patch has occurred yet. Version unchanged pending separate build approval. Previously delivered build 121 is unaffected.
