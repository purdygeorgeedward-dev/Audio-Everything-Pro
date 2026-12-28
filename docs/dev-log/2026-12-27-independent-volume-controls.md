# Separate system and player source volume (2026-12-27)

**Superseded for external sources in RC11:** the owner rejected the disabled Web/external slider and mute. The [restoration](2026-12-27-external-volume-restoration.md) retains independent built-in gain and returns external controls to actual Android media volume. The following is the historical build 119 implementation, not the current behavior.

Owner approved: large Volume-page knob follows Android side-key volume; small Player slider and mute control the built-in source independently.

- Master knob reads/writes only STREAM_MUSIC in normal playback, or STREAM_VOICE_CALL during public MODE_IN_CALL/MODE_IN_COMMUNICATION. Real min/max, actual accepted step and muted state control the visible pointer/readout, including while dragging; fixed or denied volume does not trigger EQ trim, artificial amplification or another stream write. A change in mode mid-gesture does not change the new stream. Settings observer plus visible-page polling handles side keys and route/mode changes; rotation refresh reads the same real state. Android does not expose exact OEM side-key targeting, so remote cast, Bluetooth, manufacturer-specific volume panels and call routing can differ.
- Player controls set only the existing MediaPlayer source gain; gain and last audible gain are persisted; mute restores the saved audible value. No Android stream volume operations. External sources, including Web, show an empty disabled slider and muted-looking disabled speaker, with accessible explanation. MediaController volume is output volume, not guaranteed independent source gain; it is deliberately not used.
- No modifications to the separate Volume Boost/EQ settings, artwork, player structure or source routing.

Device check: turn master knob from zero to max; compare phone keys/readback in both orientations and at safety limit; verify communication mode entering/exiting a call and mid-turn; check fixed volume without compensation. In local music/radio/podcast, set source gain and mute/unmute, confirm Android master index remains unchanged and same gain restores after relaunch. External media/Web should not show adjustable source gain and must never change master. See https://developer.android.com/reference/android/media/AudioManager and https://developer.android.com/reference/android/media/session/MediaController.

Verification: 442 source/model checks passed; new VolumeControlPolicyTests are registered for CI. Android build and owner phone testing pending; this isolated branch did not start a build.
