# Testing

What is tested, what is not, and how to run it. The short version: a plain-Java harness exercises the
model, codec and gain-curve layer. The curve arithmetic that used to be trapped inside
`EqEngine.applyCurrent()` now lives in pure `EqStore` functions and is covered here
([audit P2-8](AUDIT-2026-12-04.md#p2-8)); what remains untested is the Android plumbing around it —
effect binding, session handling, lifecycle and every `View`.

Release-specific requirements: [AEPro regression checklist](AEPRO_REGRESSION_CHECKLIST.md).

Related: [Building](BUILDING.md) · [Architecture](ARCHITECTURE.md) · [Audit](AUDIT-2026-12-04.md) · [Roadmap](ROADMAP.md)

## RC20 recovery (build 132)

Check ordinary and round launcher masks, original knob artwork, themed layer and Player mode order in both orientations. Verify original signing and package code 132. The manual routing selector is removed; legacy settings and imports migrate to the fixed output-mix route. Targeted host regression: 27 assertions passed. CI #114 passed full compile/test/package; 432 core assertions, including the new routing migration case; APK original signer and version verified. Test startup/upgrade with all former routing preferences, local, radio, podcasts and external playback transitions, Bluetooth/speaker, EQ on/off and no audible dropouts or whine. No Soundstage or gain/curve arithmetic changes.

## Stationary source selection and Web frame

8,580 Player geometry/source checks and 2,025 selector frame checks pass. On device start Now Playing at the top, tap each source, verify the row/player remain at the current scroll offset, then manually swipe to reveal the picker; repeat from a partially scrolled and fully anchored position in both orientations. Check transitions into and out of Podcasts, explicit Full screen/Done and top-level Player navigation. Web shares the outer frame, with only its search field and dark content surface; existing logo dimensions derive from increased tile width. Verify all categories, pinch and taps; no destination changes.

## Podcast size profiles and brand icon

71 profile/routing checks passed: existing portrait preference keys and values are preserved, split/full defaults 3/6, independent saved pinch overrides for both shows and episodes. On a clean profile and upgraded device rotate, open and close full screen, pinch both grids, switch collection and enter a show, and verify sizes remain independent. Adaptive icon vectors share the exact three paths/eight waveform bars from the existing header mark; orange foreground and white notification/themed foregrounds are identical geometry, all adaptive bounds within 66dp safe circle. On device check home screen round/squircle masks, themed mode, media and EQ service notifications and quick settings tile; existing in-app logo unchanged.

## Music transport

27 policy, queue, and source-routing checks passed. On the device, play at least three existing music tracks in Playlist and Folders, tap FFW and RWD after more than three seconds, and confirm adjacent tracks play in both orientations (repeat/shuffle rules unchanged). Timeline drag still seeks; built-in podcast RWD/FFW retains −15/+30 second time jumps, external app skip routes are unchanged. Check radio station traversal and the system media-session previous behavior separately.

## Landscape Player pane spacing

8,526 Player geometry/source assertions, 2,025 selector frame, 9,184 Equalizer, and 4,497 action row checks passed. On device inspect the seam between stationary artwork/analyzer and right deck: no overlap, no extra 6dp gap, left pane enlarged to 43% plus recovered gutter, right deck controls and sliders narrower, with portrait/full-screen behavior unchanged. In the geometry harness check both panes fill the available width, right controls retain usable touch cells and volume travel.

## Landscape source row and Podcast Full screen

8,332 Player geometry/source assertions, 2,025 selector frame checks, 9,184 Equalizer sizing checks and 4,497 action row checks passed. Check the six source buttons 6dp taller, roughly 2dp wider each in landscape, with halo and frame clearance; portrait/transport unchanged. In every Podcast collection/search/show page, tap Full screen: source navigation, header and left artwork disappear; the same content fills the viewport. Tap Done or Back to return to the same content and normal two-pane layout. Rotate both ways while expanded; switch between Podcast and other modes; check existing playback/list actions. Android package/device checks pending.

## Landscape Equalizer refinement

9,184 sizing checks pass: existing portrait formula exact, landscape slider height never grows, useful track travel retained for phone pane widths, upper cap and portrait restoration. Original preset controls are reparented without changing their click handlers. On device: confirm the dropdown is confined to the left pane, Save/Reset/Link on the next compact row, effects immediately beneath shortened ten-band sliders, all labels and touch responses visible, rotate both ways and confirm portrait is unchanged. CI #106 passed compile/test/package for code126; signed files independently verified and delivered. Exact APK screenshot confirms portrait Equalizer, preset and slider bounds. Emulator rotation command did not change 1080×1920 display; no landscape result. Owner device acceptance pending. Visual smoke first captures the installed Equalizer in portrait, landscape and portrait return, records preset/slider bounds and handles only the OS music/audio permission dialog during subsequent Player checks.

## RC-15 compact player and picker acceptance

CI #105 compile/test/package passed; signed APK/AAB, checksums and manifests independently verified at code125. Exact APK visual smoke installed and launched. Portrait player and Playlist screenshots show all six mode buttons; after Playlist navigation a fresh XML dump captured Android's music/audio permission dialog and the harness stopped. No landscape result; owner device acceptance pending.

6,877 PlayerPageGeometryTests and 2,025 SelectorFrameGeometryTests passed locally (8,902). Confirm actual compact matched face heights portrait/landscape, no stretch from available height, and content-fitting captions/icon. Mode tap positions the original row at the top, a further upward swipe hides it completely, the full picker fills the right viewport, and ordinary browsing leaves the left artwork and analyzer fixed. Test explicit full screen and Done from a freely scrolled position, returning and rotating. Restore existing portrait scrolling and audio functions. Actual #104 portrait screenshot displayed the player, but a stale uiautomator dump and gesture-bar swipe blocked further automation; RC15 removes old XML before every dump, retries fresh UI state and uses measured screenshot dimensions.

## RC-14 landscape player acceptance checks

CI #103 full compilation, packaging and all harness tests passed. Emulator boot and installation succeeded, but a test-harness truthiness bug prevented dismissal of the normal Permissions prompt. Visual-only #104 retries the exact delivered APK using the verified original build artifact; no new build or app changes. 

Local: 3,491 player-page geometry/source and 2,025 selector-frame assertions passed; Java 11 syntax parse passed. Verify the actual APK in portrait and landscape, both header states, six modes and repeated taps; fixed art/analyzer remains stationary and live while the right pane scrolls, the mode row reaches the top once, and each selector remains reachable. Test list fullscreen and Done, rotation while pinned or partially scrolled, album-art expand/return, long metadata and larger font, audio source switching, seek/mute/volume and podcast timing. A deliberately narrow window falls back to the existing one-column player. The optional smoke checks the actual visible album-art bounds and mode selection across landscape destinations. CI visual runner uses one explicit AVD home for both creation and launch. Device results will be recorded separately.

## RC-12 master knob restoration acceptance checks

449 volume policy/source checks passed; unchanged external volume (34), spectrum (19), external session (38) tests passed. On Galaxy: turn knob slowly and verify it tracks smoothly while dragged; release follows retained system/compensated level; compare with prior 118. Check original bounded gain compensation when stream retains a different index, external hardware key updates and mute reset compensation, media/call transition, and player slider/mute/analyzer regression. Samsung-specific finer audio increments not implemented. Do not disable other functioning controls. Existing boost and presets unchanged.

## RC-11 player volume and mute acceptance checks

34 external-volume backend and entry-point checks and 431 existing volume policy checks pass locally. On the phone: Web/other-app player slider changes real media level; mute silences and unmute restores the actual previous audible step, including after dragging to zero. Hardware volume keys and big knob readback stay in sync with shared media level. With local files/radio/podcasts, the same slider adjusts only the built-in source gain and mute restores that gain without changing Android media level. Switch modes mid-drag, rotate both ways, test a call and return to ordinary media, confirm no local-to-external drag crosses into the wrong volume route. Only an actually fixed/unavailable system output may disable the media controls; Web mode itself must not disable them.

## RC-11 spectrum display acceptance checks

19 display sensitivity/entry-point checks passed locally and are registered in CI. On the Galaxy, play material at low, ordinary and high levels; verify the segmented analyzer uses its height during sustained ordinary music, quickly recovers after loud transients, fades toward silence, preserves frequency shape, and never spills outside the display. Check local/radio/Web, portrait/landscape, and compare real volume, VU and clipping indicators before/after; display scaling must not affect them.

## RC-11 Web source acceptance checks

38 external-session policy and source-wiring checks pass locally and are registered in CI. Use the owner's Galaxy A26: play Suno, open YouTube Music from Web, start a track, return to Now Playing, verify title/artwork/timeline and transport follow the actual playing track. Pause and resume, then switch back. Repeat across two browser destinations sharing one Android session and between separate apps. Compare Android's media notification if a site does not supply new metadata. Verify portrait and landscape, local files, radio, podcasts and existing EQ controls. See [handoff investigation](dev-log/2026-12-27-web-source-handoff.md).

## RC-7 device acceptance checks

Before release, run the [regression checklist](AEPRO_REGRESSION_CHECKLIST.md). The local Player geometry/source suite passed 477 assertions. Verify the six mode buttons are one physical row at every intermediate page scroll position; tapping each aligns the row at top with its selector, including Podcast and return routes. Confirm the selector bottom toolbar is reachable, the chevron returns to Now Playing, and fullscreen/Done and orientation changes keep alignment. Check 1 dp spacing, exact Earbuds 10-band curve, existing factory/custom curves unchanged, Link enabled on first install but explicit off retained after upgrade, and removed redundant podcast hints with actionable error states preserved. CI tests augment, not replace, phone checks.

## RC-6 device acceptance checks

16 isolated PlayerStepPolicy tests passed during source verification and are wired into CI. On the Galaxy A26, test the first and only seekable podcast episode while playing and paused in both views: rewind from 1:18 to 1:03; fast-forward 30 seconds; clamp at the beginning and end. Live, missing and non-seekable entries must not offer time-step actions. Confirm local and external transport behavior unchanged.

## RC-5 device acceptance checks

[CI #90](https://github.com/purdygeorgeedward-dev/Audio-Everything-Pro/actions/runs/51862689232) passed at `4fef19818e2cbcb2bb380d15445c66454996f449`: release-signed APK and AAB, APK certificate matches RC-4, AAB bundletool validation passed, 395 core assertions, 12 timeline checks, noise-profile tests and eight review-access checks. Verify all six selector routes and the return chevron, nine starter logos, new Web shortcuts, and all six Advanced controls including circular rotation, reset and gesture release. Keep virtualizer functionality as a separate DSP issue.

## Beta.40 device acceptance checks

Verify the A26 5G with header expanded and folded, all transport and source buttons visible; swipe to selector and back. Confirm three analyzer text lines plus upper/lower blank lines, sharp publisher cover or cached fallback offline, and transparent navigation in gesture and three-button modes. CI #55 passed (388 assertions, 0 failed); device acceptance checks remain open.

## Unreleased podcast Now Playing timing check

At short viewport heights or larger font scales, verify the podcast cover may shrink further to fit analyzer/control rows; when height is available it returns to its preferred square size. Music/radio/external cover sizing is unchanged.

Verify podcast transport buttons are taller by the removed timing row's effective height plus 8 dp, the seek slider is 28 dp, cover and analyzer gaps are 2 dp, and all captions/controls fit without reducing the artwork or analyzer padding. Switching to music/radio restores 38 dp transport, 32 dp seek and original gaps. Compact strip buttons are 46 dp; the compact seek row is 40 dp with no extra transport margin.

Play a podcast in Now Playing and confirm the analyzer's third line shows elapsed / total duration, the seek slider has no separate timing row, and all transport icons fit better. Seek and watch time updates over hour boundaries; loading/error status remains visible. Switch to music, radio and external playback and verify their original timing row returns. The analyzer retains three fixed rows plus top/bottom blank lines.

## Unreleased podcast strip check

Verify −15s, Pause/Play, Stop, +30s and Speed captions below the existing icons/multiplier in the compact podcast strip and Now Playing. Ensure no clipped labels at phone width and no changes to source navigation or music transport.

Verify the top podcast browsing buttons have icons beside their labels and remain readable at 360 dp; Follow changes its icon to a check when subscribed.

Play an episode and open the podcast browser. Confirm the compact transport strip shows classic double-triangle rewind (15 seconds), play/pause, stop, fast-forward (30 seconds) and the speed multiplier in the same metal style as Now Playing; test the state and action of each button. Java syntax and icon-name checks passed; Android rendering remains to verify.

## Beta.41 player and radio acceptance checks

On the A26 5G: watch the artwork and analyzer during playback, across minute/hour boundaries,
radio LIVE/paused transitions and podcast BPM changes. Cover geometry and timeline row height should
remain steady, including with the header expanded/folded. Verify the three analyzer lines and two
blank lines still fit and the seek knob remains usable. Open Radio: the curated dial stays first;
popular stations load below it, favorites/search remain independent, reopening offline shows cached
station entries and downloaded logos, and selecting a station still requires a network for streaming.
Confirm thumbnail loading does not reduce the Now Playing cover resolution; clear app cache and
verify it is repopulated. Check the disk cache stays within 16 MiB and preserves transparent logos.

Local Java syntax checks and radio cache logic tests with Android API shims passed (compressed
snapshot, count/TTL, thumbnail/cover separation, codec selection and eviction). Real Android
rendering, compression and playback still require CI and device checks.

## Experimental noise alignment

Open the overflow menu → Noise alignment (experimental). Use a low speaker volume, pause music,
record a steady 40–500 Hz hum at the default six seconds, and confirm that the displayed reference and inverse are opposite
at zero offset. Play inverse starts muted. Increase level gradually, test the ±1 ms and ±1 sample
nudges, and compare the microphone residual to the original. Stop if noise increases. Verify that
silence and nonperiodic noise are rejected; closing, backgrounding, audio focus loss, and output route
changes stop the session. There is no live microphone-to-speaker route and no saved recording.
With microphone permission ungranted, tap Record and allow it: capture should start without a
second tap when the dialog is foregrounded. Deny it and confirm a permission message. Turn off
device microphone access and verify a muted/no-signal message (not “no steady hum”). With access
restored, verify capture completes at the selected duration (check 3, 6, 10, and 20 seconds), and that a noisy but nonperiodic sample is
reported as recorded, not a microphone failure. Background the app mid-capture to verify it stops.
Actual acoustic cancellation is not guaranteed and requires A26 5G/device testing.

Standalone DSP regression: compile `NoiseProfile.java` with `tests/NoiseProfileTests.java` and
run `com.buddyapps.kokerqualizer.NoiseProfileTests`. Tests cover six synthetic frequencies,
periodicity, amplitude bounds, phase wrap, inverse and nonperiodic rejection.

## The harness

| | |
|---|---|
| Entry point | `tests/KokerUnitTests.java` — `public static void main(String[])` |
| Support | `tests/android/util/Base64.java` — 23-line shim, see below; `tests/org/json/*.java` — real `org.json` for the JVM (the SDK jar only has stubs) |
| Size | 40 named cases, 388 assertions; all passed in CI #58 (1.0.0-beta.41, 2026-12-15), alongside standalone noise-profile regressions |
<!-- 2026-12-13 old: | Size | 40 named cases, 388 assertions; all passed in CI #40 (1.0.0-beta.27, 2026-12-13) | -->
<!-- 2026-12-13 old: | Size | 40 named cases, 388 assertions; all passed in CI #39 (1.0.0-beta.26, 2026-12-13) | -->
<!-- 2026-12-13 old: | Size | 40 named cases, 377 assertions; all passed in CI #36 (1.0.0-beta.23, 2026-12-13) | -->
| Framework | none — a `check(String name, boolean cond)` assertion helper plus a `runCase(...)` runner that isolates each case |
| Exit status | `0` all passed, `1` if any assertion failed or a case threw — safe for CI |
| Shipped in APK | no |

Each check is one line: `check("clamp NaN -> 0", EqStore.clamp(Float.NaN, -18f, 18f) == 0f);`.
Checks live in named `private static void` cases that `main` registers with `runCase`, which catches
anything the case throws and keeps going, so one broken case cannot hide the rest
([audit P4-3](AUDIT-2026-12-04.md#p4-3)). Each case prints `ok   <name> (N ms)` or `FAIL <name>`;
failed assertions print `FAIL: <name>` to stderr, and the run ends with
`KokerUnitTests: N assertions passed, M failed.`

**Why the Base64 shim exists:** `AutoEqCatalog` uses `android.util.Base64` for the `KOKER1:` share
code. On a desktop JVM the class comes from `android.jar` as a stub that throws
`RuntimeException("Stub!")`, so `tests/android/util/Base64.java` is compiled ahead of the platform jar
and shadows it. Any new test that needs another `android.util` class will need the same treatment —
which is a strong argument for keeping pure logic in classes that do not import `android.*`.

## Run it

Run these commands from the repository root with a JDK and the Android SDK installed. Set
`ANDROID_HOME` or `ANDROID_SDK_ROOT` if your SDK is outside `~/android-sdk`.

```bash
SDK_ROOT="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/android-sdk}}"
COMPILE_SDK="$(sed -n 's/^compileSdk=//p' app.properties | tail -n1)"
PLATFORM="$SDK_ROOT/platforms/android-$COMPILE_SDK/android.jar"
mkdir -p build/test
javac --release 8 -Xlint:-options -encoding UTF-8 -classpath "$PLATFORM" -d build/test \
  java/com/buddyapps/kokerqualizer/EqStore.java \
  java/com/buddyapps/kokerqualizer/LinkedBandDrag.java \
  java/com/buddyapps/kokerqualizer/KokerLog.java \
  java/com/buddyapps/kokerqualizer/AutoEqCatalog.java \
  java/com/buddyapps/kokerqualizer/MeasurementAnalyzer.java \
  java/com/buddyapps/kokerqualizer/AudioSessionGate.java \
  java/com/buddyapps/kokerqualizer/KokerWork.java \
  java/com/buddyapps/kokerqualizer/PlayerQueue.java \
  java/com/buddyapps/kokerqualizer/PlaylistColumnLayout.java \
  java/com/buddyapps/kokerqualizer/PlaylistSearch.java \
  tests/android/util/Base64.java tests/org/json/*.java tests/KokerUnitTests.java
java -cp "build/test:$PLATFORM" com.buddyapps.kokerqualizer.KokerUnitTests
```

The [CI workflow](../.github/workflows/ci.yml) runs the same harness. Keep the source list in
sync with CI. The test-only `org.json` classes replace the Android SDK stubs on the JVM.

Radio divider geometry and gesture-axis checks (independent pure-Java harness):

```bash
javac --release 8 -d build/test java/com/buddyapps/kokerqualizer/RadioColumnLayout.java \
  java/com/buddyapps/kokerqualizer/PlaylistColumnLayout.java tests/RadioColumnLayoutTests.java
java -cp build/test com.buddyapps.kokerqualizer.RadioColumnLayoutTests
```

## What is covered

| Area | Checks |
|---|---|
| Numeric safety | `clamp` with `NaN`, `±Infinity`, above-max, below-min |
| Text safety | `firstCodePoint` with ASCII, blank input, surrogate pairs (emoji monogram) |
| Band math | `resample10To15`, `to5Bands`, including `null` input |
| Band editing | `apply5BandChange` keeps 10- and 15-band arrays consistent |
| Preset copying | `EqPreset.copy()` normalises to 10 bands, derives 15, leaves the source untouched |
| Labels | `limiterCeilingLabel`, `bassStyleName`, `reverbName` — including unknown-index fallback |
| Share codes | `KOKER1:` encode/decode round-trip |
| Catalog | `AutoEqCatalog` profile caching |
| Player queue | Play order, shuffle, repeat, sorting, and track metadata helpers |
| Pro UI model | Per-preset Bass/Treble/Compressor/Limiter toggles, Pro settings, the ten genre presets added once on upgrade |
| Unsaved edits and reset | Live curve kept apart from the saved preset; Reset restores factory or saved values |
| Linked Bands | `LinkedBandDrag` falloff, reversibility, other presets untouched |
| Pop preset | Pop factory preset and its one-time migration |
| Playlist layout | `PlaylistColumnLayout` divider dragging, saved widths, folder dividers (no minimum width, icon column follows text size) and scroll arbitration; `PlaylistSearch` on-device matching |
| Source checks | No self-recursive `@Override`s, status banner tags are resource ids, drawer version read at runtime |
| Session broadcasts | `AudioSessionGate` accepts an observed playback, delays a session the platform did not list, and rejects an unknown open that names no package |
| Measurement capture | `PcmFramer` joins short microphone reads into one FFT frame and keeps the leftover tail |
| Gain curve | `computeEffectiveGains` — flat preset, ±18 dB clamp, NaN/Infinity bands, tilt, loudness weight, solo window, highway boost ([P2-8](AUDIT-2026-12-04.md#p2-8)) |
| Auto-gain | `peakGainDb` and `autoGainCompDb` — threshold, 0.55 dB/dB slope, 12 dB cap, non-finite input |
| Band mapping | `interpolateGainAt` / `resampleGains` — log-axis midpoint, endpoint clamping, monotonicity, empty and null layouts ([P2-7](AUDIT-2026-12-04.md#p2-7)) |
| Measurement DSP | Impulse FFT flatness, tone peak bin, Hann normalisation, zero-padding, band response, normalisation, dip → boost, cut-only, trust window, deadband, ±6 dB cap, 6 dB boost budget, quality flags, log-axis gain mapping ([architecture](ARCHITECTURE.md#measurement-assistant)) |

That list is the project's real safety net: it is why a preset cannot corrupt itself through a bad
slider value, and why the curve a 5-band HAL receives is the same shape the deck draws.

## What is not covered

Ranked by risk — these are the tests worth writing next:

1. **`EqStore` persistence round-trip** — save → load → compare, and the migration path for
   `formatVersion` ([P2-2](AUDIT-2026-12-04.md#p2-2)). The store needs a `Context`, so this either
   needs a fake prefs layer or a pure serialise/deserialise entry point.
2. **Import validation** — truncated JSON, missing envelope, duplicate-ID import
   ([P2-2](AUDIT-2026-12-04.md#p2-2)).
3. **Sleep timer** — deadline persistence and end-of-track re-arm
   ([P0-3](AUDIT-2026-12-04.md#p0-3)).
4. **Intent handling** — extra validation in `BluetoothAndBootReceiver`
   ([P1-1](AUDIT-2026-12-04.md#p1-1)).
5. **`Settings` snapshot isolation** — a test that mutates settings from one thread while the curve
   is computed from another, once [P2-3](AUDIT-2026-12-04.md#p2-3) makes `Settings` immutable.
6. **Anything visual** — no instrumentation, no screenshot tests, no emulator job. All UI verification
   is manual and described in [CONTRIBUTING.md](../CONTRIBUTING.md#pull-request-checklist).
7. **Measurement capture on real hardware** — `MeasurementAnalyzer` is covered, but `AudioRecord`,
   `AudioTrack`, device mic response, speaker placement and room acoustics are not. The first real
   check is the manual matrix row below.

<a id="ui-previews"></a>
## UI previews

Screens are previewed before a push with a Robolectric render harness that a working session sets
up outside the repository (it is not committed, so a new session has to set it up again). Renders
are kept in the project files under `audio-equalizer-pro/previews/<change>-<date>/`, usually as
before/after pairs at a 6.7" phone size (`_67`) and a small phone (`_small` or 360 dp), portrait and
landscape. A preview is not a phone check; the owner checks on the Galaxy A26 phone.

<a id="adding-a-test"></a>
## Adding a test

1. Write a `private static void` method, then register it in `main` with
   `runCase("what it proves", KokerUnitTests::yourMethod)` — never call it directly, or one throw
   aborts the remaining cases.
2. Use one `check(...)` per assertion with a name that reads as a sentence.
3. If it needs Android types, check whether the logic can be extracted into a pure static method
   first — that is the preferred fix, because it improves the production code too.
4. Run the harness and confirm the exit status is `0`.
5. If you had to add a class to the `javac` list, update CI and this page.

<a id="manual-test-matrix"></a>
## Manual test matrix

Until instrumented tests exist, every release must be hand-checked against this table. It is the same
checklist referenced from the PR template.

| Scenario | What to confirm |
|---|---|
| Fresh install, no permissions | Deck loads, EQ applies, no crash, permission prompts appear one at a time |
| Effects conflict | With another app controlling DynamicsProcessing, check that the engine tries the configured fallback and shows a blocked status if the fallback also lacks control |
| Preset drag | No jank, curve follows the finger, sound follows the curve |
| Rotation, portrait ↔ landscape | Deck, orb and Car Mode re-layout; no lost knob focus; an open sub-panel and the preset chip strip re-fit without a recreate ([P5-3](AUDIT-2026-12-04.md#p5-3)) |
| Bluetooth connect / disconnect | Auto-start, assigned preset, return-to-speaker on disconnect; one connection starts the service once, not twice ([P1-1](AUDIT-2026-12-04.md#p1-1)) |
| Screen off for 10 minutes | DSP still applied, battery not visibly drained, visualiser not capturing |
| Sleep timer 15 min | Audio fades and stops; survives a process death only after
[P0-3](AUDIT-2026-12-04.md#p0-3) |
| Widget buttons | All three work; a broadcast from another app is rejected |
| Built-in player | Local tracks and radio play through the EQ, and switching between them updates Now Playing; no track is picked until you choose one |
| Pro screen | Volume, Equalizer, Presets and Player tabs match the mockups in the chosen accent; collapsible top bar folds and unfolds, and a downward swipe on the folded bar opens it (1.0.0-beta.23); Back steps through tabs and screens and never leaves the app |
| Playlist text size | Menu > Playlist text size lists 7 to 18 sp; pinching the playlist or the full-screen editor changes the size; headings shrink with it; column dividers drag to any width (1.0.0-beta.23) |
| Equalizer switches | Bass, Treble, Compressor and Limiter switches show whole on a 360 dp screen (1.0.0-beta.22); Link button glows while bands are linked |
| Other apps' playback | With notification access on, play in another app (a browser): the Player shows that track, its buttons control it, the slider follows its timeline and seeks when the app allows; the built-in player takes over when it plays |
| Now Playing cover | Tap the cover: it covers the top of the player, frame included, fitted to width; tap closes; changing track or tab closes or follows it (music only) |
| Podcasts | Search (Podcast Index), follow, stream or download an episode, play it offline, speed 0.75x to 2x; **the EQ applies at every speed** (owed by the owner) |
| Podcast image grids | Open a show with many episodes (4 columns): every tile keeps its image, none flips between the episode image and the show cover; scroll down and back; Discover grid covers stay steady too (831347f, 1.0.0-beta.24) |
| Accent color button | All tools > Settings and Player > Settings: Accent color shows the rainbow wheel with the current accent in the center; pick a new color and the center follows; a new install starts on #FF931F (hue 31), a saved #FFA21F or #FF8A1F moves to it, any other pick stays (5cc24fd, 1.0.0-beta.24); the Orange swatch is #FF931F and its ring shows on a fresh install, a saved #FF6600 moves to it (e8cc71c, 1.0.0-beta.25) |
| Podcast downloads | Download, list, play offline and delete saved episodes (owed by the owner) |
| Playlist editor | Text size 7 to 18 sp by pinch and ⋮ menu, columns resize with no minimum, full-screen editor follows the text size |
| Folders view | Pinch and ⋮ Playlist text size change the Folders text too (shared setting); Folder/Tracks and Filename/Artist/Dur dividers drag to a sliver; Full screen opens with thin side and bottom margins and Done closes it; tapping a folder with subfolders goes one level down, "Songs in this folder" opens its songs, "Up one folder" and Back go up a level; a sideways drag on the list slides long names to their end and a vertical swipe still scrolls; divider drags still work (2426599, unbuilt) |
| Reverb | Acoustic Space presets change the sound of the built-in player only |
| Radio search row | Player > Radio with the top open: search field and Full screen share one row, Full screen label whole, stations visible below; Favorites only hides the search and Full screen fills the row; in full screen the search sits beside Done (8261e36, unbuilt) |
| Loudspeaker (test) | Mic is live only while the button is held; feedback shift and limiter on by default |
| Online covers | Off by default; when turned on in Player > Settings, a track with no embedded art gets a cover |
| Shutdown ⏻ | Effect released, orb removed, notification gone, other apps paused |
| TalkBack | Every deck band is focusable and adjustable in 0.5 dB steps, the rotary knobs expose scroll actions, and the morph pad/orb announce their state ([P3-1](AUDIT-2026-12-04.md#p3-1)) |
| Mic measurement | Six seconds of pink noise on speakers; a usable result shows per-band cuts; the previous preset is restored on stop and on leaving the panel; the new preset is not applied over the old one |
| Measurement history | Create two measured presets; both appear newest-first with time and cut/boost summary; **Load** activates one; **A/B** activates it and taps compare against the earlier preset; deleting a row keeps the preset; rename a measured preset and its row shows the new name; delete a measured preset and its row disappears (and an A/B row pointing at it falls back to flat) |
| Status banner | Copy a preset, queue a track and set a sleep timer in quick succession: one banner replaces the previous message, TalkBack announces it, tapping dismisses it, and nothing stacks at the bottom of the screen |

## See also

- [Building](BUILDING.md#run-the-tests) — the same commands in the build context
- [Architecture](ARCHITECTURE.md) — why `EqEngine` is hard to test today
- [Audit](AUDIT-2026-12-04.md#p2-8) — the testability finding
- [Roadmap](ROADMAP.md) — when coverage work is scheduled

### Now Playing: top header fold regression

Start external playback (the analyzer shows “External playback controls”) and open Now Playing. Toggle the top chevron twice. Compare screen coordinates: the analyzer’s top and bottom and the timeline must stay at the same Y positions, with no empty strip opening between them. The picture box grows in width and height together: its visible frame stays square in both header states. When width caps the square, any leftover height is above it, not between the analyzer and timeline. Repeat with a built-in podcast, then tap its cover to expand and close it without moving the analyzer. Check portrait and landscape separately.

### Web lower deck

From the upper player, tap Playlist, Folders, Radio, Web and Podcasts. Each source button keeps the upper player visible with no picker or Android settings opening. With Web selected, swipe up to reach the lower deck. Verify all ten sections are visible on scroll, search for Suno and for a domain, then clear search. Tap YouTube and Suno with their native apps installed, if available; verify that the launch starts in the configured default browser. Return to AEP and use Back to player. Repeat Web with notification access disabled: the category switch stays in the player, and Enable playback detection is only on the lower deck. Actual site playback and detection depend on the website and Android.

### Now Playing: common tape-deck controls

With no selection, with a local track, and with a podcast selected, confirm the five labels remain on the same baseline before and after tapping PLAY. With a seekable track and a podcast, verify RWD goes back 15 seconds and FFW advances 30 seconds without skipping to another track. Repeat in Web with a seekable session. On non-seekable live radio all five positions and labels remain present, but RWD and FFW are unavailable.

### Podcast episode grid has no mini-player

Start an episode and scroll to its episode grid. The grid must not show a second title, playback timeline, transport, or speed controls at the bottom while playing, paused or stopped. Return to the upper player: its title and controls must still work.

### Podcast episode actions

In episode grid and list, tap an unsaved episode to stream. Long press for Stream and Download. Verify progress is a small status badge instead of a button. Once saved, tap to play locally and long press for Play saved copy or Remove download. Confirm removing a downloaded-only episode refreshes the list, and show-cover long press still offers Follow/Unfollow.

### Radio analyzer

Play a supported station that supplies ICY track information. Check station name, known channel/frequency, larger artist line and track title below it. Switch stations and check no stale details carry over. On a station without matching metadata, confirm the station name remains visible and playback is unaffected.

## RC-8 Radio artwork and divider regressions

- RadioLogoPolicyTests: old 512 KiB boundary, actual Indie Pop Rocks size (544,991 bytes), inclusive 1 MiB cap and two rejected oversize inputs; exact byte preservation and bounded retry schedule. Actual publisher PNG also passed the transfer routine in local QA.
- RadioStarterDialTests: nine exact known station URLs, no incorrect channel substitutions, saved logo override and curated-first ordering.
- RadioColumnLayoutTests: 327 geometry assertions; PlayerPageGeometryTests: 477 prior checks. Both pass locally.
- Device: clean logo cache and existing installation, open the Radio list with a slow/unavailable station directory, select Indie Pop Rocks, confirm artwork both in list and Now Playing; retry after transient network failure, select different station during pending retry, check offline cache and existing divider interactions. Do not clear user data to perform routine upgrade testing.
