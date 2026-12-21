# December 21, 2026: speakerphone mic while profiling room noise

Record alone uses Android's communication route and built-in microphone, with media output temporarily muted. If a call or other communication session owns audio, the route is unavailable, or media cannot be muted, no recording starts. If the route or mute is lost during capture, recording stops; partial samples remain visible. The recorder releases its audio settings when Capture finishes, stops, or fails. It never forwards the mic to the speaker. Play inverse and its existing output level limit are unchanged.

No claim that the communication path is more sensitive: platform processing may suppress the noise being profiled. This change does not set Do Not Disturb, ringer volume, or notification volume. Android routing and hardware effects need on-device verification. No new version or release in this change.
