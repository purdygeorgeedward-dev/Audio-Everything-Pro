<p align="center">
  <img src="audio-everything-pro.jpg" width="100%" alt="Audio Everything Pro logo">
</p>

**Your music. Your sound. You're in control.**

A native Android equalizer, music player, internet radio and podcast player by **Purdy Design**, inspired by classic hi-fi components. Brushed-metal panels, illuminated controls, analog-style VU meters and a customizable accent color bring the stereo experience to your phone.

> [!IMPORTANT]
> **Our goal is to give you the best possible sound from whatever you are listening to.**
>
> Audio Everything Pro supports your listening experience. It does not replace the services you use. We offer equalizer support and compatible media controls, not access to third-party content or subscriptions. We do not bypass subscriptions, advertisements, access controls or service terms. Sign in and subscribe directly with each service using your own account where required. Audio Everything Pro is not affiliated with those services.

<p align="center">
<img src="screenshots/volume.jpg" width="31%" alt="Volume dial and boost control">
<img src="screenshots/equalizer.jpg" width="31%" alt="Ten-band equalizer with the Phone Speaker preset">
<img src="screenshots/presets.jpg" width="31%" alt="Genre preset library">
</p>

## Sound control

Switch between 5-, 10- and 15-band equalizers, adjust bass and preamp, stereo balance, virtualizer and reverb, and shape dynamics with compression, automatic gain and anti-clipping limiting. Live spectrum and stereo meters provide visual feedback. Save custom presets and favorite built-in profiles.

## Music and internet radio

Play local music, browse folders, organize playlists and listen to internet radio. Discover stations through Radio Browser or enter a direct stream URL. The curated dial and cached popular station entries remain available offline; streaming itself requires a network. The player includes album artwork, transport controls and visualizers.

When the built-in player is idle, the Player follows whichever app is playing (with notification access), shows its title and timeline, and controls it where that app allows.
<!-- 2026-12-13 old: Control compatible external media sessions, such as Spotify. --> Discover podcasts, search by show or creator, and follow favorites. The Podcasts screen streams public episodes over http or https and remembers where you stopped. You can still add a show by feed URL.

<p align="center">
<img src="screenshots/external-player.jpg" width="38%" alt="External playback deck and navigation">
<img src="screenshots/playback-controls.jpg" width="38%" alt="Expanded transport controls and volume slider">
</p>

<p align="center">
<img src="screenshots/radio.jpg" width="38%" alt="Internet radio station list with station logos">
<img src="screenshots/podcast-discovery.jpg" width="38%" alt="Featured podcasts and search">
</p>

### Playlist editor

Drag the column dividers in the header to adjust widths; columns have no minimum width. Pinch or use the menu to set the text size from 7 to 18 sp, and the full-screen editor follows it.
<!-- 2026-12-13 old: Drag the column dividers in the header to adjust widths (Beta 14, in the separate-column layout). -->

[Earlier screenshot of the landscape playlist editor](screenshots/playlist.jpg)

## Make it yours

Orange is the default accent. Choose from ten color swatches or select a custom hue. Configure audio engine hook modes, automatic loudness, gain transitions, visualizer behavior and haptic feedback.

<p align="center">
<img src="screenshots/audio-settings.jpg" width="38%" alt="Audio engine modes and gain settings">
<img src="screenshots/accent-color.jpg" width="38%" alt="Accent palette and custom hue, saturation, and brightness">
</p>

## Car Mode and calibration

Use large preset controls in Car Mode, assign profiles to Bluetooth devices, and switch profiles when connecting headphones or USB audio devices. Built-in test tones, speaker calibration and microphone measurement tools help refine your sound. Presets can be backed up as JSON.

## Web media and experimental audio tools

The Web deck provides a categorized, searchable catalog of browser shortcuts to music, news, video and AI media services, including iHeartRadio, TuneIn and SiriusXM. Audio Everything Pro complements these services rather than replacing them: it offers equalizer support and, with optional playback detection enabled, media controls through Now Playing where Android and the selected service permit. Shortcuts open the official web player; users can also use the service's official app. Seeking uses the timeline knob rather than accidental track taps; the speaker button mutes and restores Android media volume.

The Room Noise tool samples a microphone signal to identify steady room hum. It is experimental, not general active noise cancellation or hearing protection. Device microphone processing can affect the result; the capture experiment requests the built-in microphone and attempts to disable Android noise suppression for its own recording.

## Release candidate status

This 1.0.0 source is the closed-test candidate and includes a review access code option for authorized app reviewers. The regular subscription and prices are unchanged. Google Play testing and device validation are pending; it is not a production release. The planned subscription is $1.99/month or $19.99/year, with actual regional pricing supplied by Google Play. See [the release candidate checklist](docs/releases/v1.0.0.md) and [Play readiness](docs/PLAY_READINESS_2026-12-21.md).

Known limitations to exercise during testing include compatibility of EQ and external media transport with different Android devices, permission and audio routing behavior, the experimental room-noise profiler, and subscription/restore behavior on Play. Third-party Web tile logos were removed for Play readiness; shortcuts remain.

## Download

[GitHub Releases](https://github.com/purdygeorgeedward-dev/Audio-Everything-Pro/releases) provides published versions and source archives. See [release records](docs/releases/) and the [changelog](CHANGELOG.md).

Installer distribution is planned through Google Play. Signed CI artifacts are reserved for owner testing and Play upload; public GitHub releases contain source archives and release notes.
<!-- 2026-12-13 old: Test builds may be debug-signed. -->

<!-- versions:start -->
| | |
|---|---|
| Version | 1.0.0-soundstage.1 (`versionCode` 130) |
| Min SDK | 28 |
| Target SDK | 36 |
| Compile SDK | 36 |
<!-- versions:end -->

Android 9 or newer. Audio effects depend on device support.

## Privacy and source code

<!-- 2026-12-13 old: No ads, trackers or third-party SDKs. ... Built with Java and native Android APIs without Gradle. -->
No ads or trackers. The one SDK is Google Play Billing, for the subscription. See [privacy documentation](docs/PRIVACY.md). Built with Java and native Android APIs without Gradle (a small Gradle step only fetches the billing library). See [build instructions](docs/BUILDING.md) and the [documentation index](docs/README.md).

## License and credits

Audio Everything Pro is developed by Purdy Design, based on [Kokerqualizer](https://github.com/StallionNz/kokerqualizer) by StallionNz. Licensed under [Apache 2.0](LICENSE). See [NOTICE](NOTICE) for attribution.
