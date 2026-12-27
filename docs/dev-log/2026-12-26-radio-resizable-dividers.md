# 2026-12-26 — Radio station listing dividers

Owner request: “I need the dividers in the radio station listings in AEpro to be movable. Also, the star column should be closer to ths left edge.”

## Implemented

- Both existing vertical grid lines (after the star column, and before Location/Genre) resize horizontally by dragging from a station row. No extra header, buttons or artwork. The fixed 44 dp station logo cell and existing two-line location/genre layout are retained at ordinary phone widths.
- Default star column center is now 18 dp from the row's left edge instead of 25 dp; row right padding stays 10 dp. The star and favorite tap boundary share the same live geometry. The star does not overrun a narrowed cell.
- Divider positions survive app restarts via a separate radioColumns preference; playback, list filtering, and Playlist/Folders column settings are not changed. A vertical movement still scrolls; taps still favorite or play; a horizontal drag cancels the original row touch so it cannot also start playback. A second finger terminates a radio divider drag without jumping the selected pointer.

## Verification

- Java 8 source/target pure-Java test: 327 assertions passed (default alignment, both dividers, hit testing, independent boundaries, persistence/invalid prefs, gesture classification and narrow/landscape/extreme resizing). Added the same regression harness to the existing manually dispatched CI job.
- Existing RC7 Player page geometry/source regressions: 477 assertions passed. Java parser accepted four changed production classes and the test. Git diff whitespace check clean.
- Full Android compilation, visual and touch tests remain pending for the next authorized build. On Galaxy A26 check gestures from visible radio rows (both lines), radio Favorites/search, width restoration, orientation/fullscreen changes, star/play hit targets, vertical scroll and distinct Playlist/Folders widths. No version bump or release in this source change.
