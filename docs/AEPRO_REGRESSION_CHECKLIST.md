# AEPro release regression checklist

Owner-confirmed requirements and tests consolidated December 26, 2026. Maintain this checklist whenever an approved UI or behavior correction is made. It is a test record, not permission to redesign any screen.

## Player and selector

- RC10: portrait is the baseline; both orientations are required. Check all six mode buttons after rotation, complete Playlist/Radio/Folder action labels and Add plus, all five Podcast tabs and search glow, one-line SoundCloud label, and consistent frame clearance without overlapping borders. Verify real touch and scroll paths on the Galaxy; screenshot smoke is a supplement, not a substitute.

- Landscape mode row must never collapse into six blank metal strips. Measure natural Player controls before fitting short viewports; when controls exceed viewport, keep actual height and scroll the same row to the selector top. Test real Galaxy landscape with open/folded header and portrait rotation; all six titles and icons visible, no duplicate row, selector/footer reachable.

- Master volume knob: ordinary Android media stream or voice/communication stream based on public mode; never synthetic gain compensation; accepted readback and side-key tracking, including call start/end, fixed-volume route, denial, and hardware range. Check call and music separately, TV/Bluetooth volume routing, real supported step size, and that small local source volume/mute cannot move the master; external source slider does not pretend to offer separate gain. Native call minimum may not be silent. Test source mute restoration across restart.

- RC9: no oversized separate Full Screen controls; compact controls only for genuine expanded list/editor functions. Expanded lists hide the existing shared row (do not add a second), Done returns it. Check 4/8 Web grid and swipe navigation. Playlist/Folders/Radio footer icons precede labels, 44dp controls flush to usable bottom edge. Folder path single-line; sortable headings half height, dividers remain usable. Podcast collection navigation one row, no duplicate heading or +/- controls; pinch remains, search glow clearance and actual title/feed navigation retained. No duplicate Settings heading. Verify the complete layouts on Galaxy A26 portrait and landscape, with all controls readable.
- Folder MP3 tap and deliberate selection then Play use the same exact track, active external session cannot reclaim the explicitly selected Folder track while paused/blocked. Android audio focus is respected; retry after a call. Verify Next/Previous remain in the open folder and Web unaffected.

- Exactly one six-button source-mode row on the continuous vertical player page. The same row moves with the whole page to its intended position when a source is selected. Scrolling between top and selector must never reveal a second row. Test each mode: Playlist, Folders, Radio, Web, Settings, Podcasts.
- Return from every selector to Now Playing; test swiping in both directions, intermediate scroll offsets, expanded/folded header, landscape/portrait and full-screen list. Confirm no controls are hidden or duplicated.
- One narrow 1 dp face gap between adjacent source-mode buttons; original artwork, icon and caption alignment, height, and equal touch targets retained. Keep the selected-state glow subtle and beneath the button, not painted over its face. Do not alter approved graphics.
- Podcast rewind seeks backward 15 seconds, fast-forward seeks forward 30 seconds within a seekable episode, even if first/only in queue. Clamp at start/end. Verify playing and paused in Now Playing and compact player. Live or unavailable sources must not offer impossible seeks; existing local and external media behavior preserved.
- Ensure seek thumb can be dragged; preserve the approved thumb-only timeline behavior and existing transport layout. Volume/mute should work as previously approved.

## Equalizer and presets

- On a fresh install and on upgrading from the earlier release, verify separate Gothic, Phone Speaker, Headphones, and Earbuds entries.
- Earbuds exact 10-band values from owner's original screenshot, 31 Hz through 16 kHz: +3.5, +4.0, +1.5, −2.0, −5.5, −2.0, +1.0, +3.5, +4.0, +3.0 dB. The 15-band curve uses existing interpolation.
- Existing custom profiles, their values and current selection are preserved on upgrade. Factory restore works; intentionally deleted newly migrated presets stay deleted unless restored by the owner.
- Linked Bands / Link enabled by default for fresh installs or missing setting. Explicitly saved off/on choices persist. Check coordinated adjacent-band movement and on/off behavior without changing the existing curve or drag math.

## Web, Radio and Podcasts

- Music first in the Web catalog; Suno and Udio adjacent. Keep previously approved service shortcuts and original artwork. No subscriptions or ads bypass.
- Do not introduce redundant instructional labels. The rejected introductory podcast hint and Featured/Top-20 status chatter should not occupy panel space; retain genuine actionable loading/error feedback, search and required credits.
- Default podcast and radio logos should appear as available, correspond to the correct named source and retain aspect ratios. Test online and cached offline separately. Only explicitly approved existing artwork may be used. Do not misstate remote-only artwork as bundled.
- Radio listings: drag each existing vertical divider horizontally from a row (no new header); both visible dividers move independently, the favorite star starts closer to the left edge, station logos retain their size at normal widths, and widths persist across launch/rotation. Verify tap-to-favorite, tap-to-play, vertical scrolling, favorites and search lists, and that Playlist/Folders widths are unaffected.
- Verify the official Indie Pop Rocks logo on a fresh cache, after selecting the station on build 118, and again offline after successful caching. Its 544,991-byte original must pass the 1 MiB transfer cap; over-limit files remain rejected. Simulate a transient failure and switch stations during a retry; ensure the right artwork appears without delaying audio or reverting to a different channel logo.
- Check curated Radio stations first, dynamic top 100 after, source sorting and selection behavior. Do not silently replace the identity of any station.

## Release procedure

- Audit every pending owner-approved change against the exact intended commit before starting an explicitly authorized build. Compare the actual built commit, version, signing, artifacts and tests; do not confuse a staged fix with an installed build.
- Run existing unit tests and new regression cases for all affected source paths. Confirm visual and gesture behavior on the Galaxy A26 with screenshots or direct owner confirmation; a successful compile is not visual verification.
- Update the dev log and release notes with exact scope, verified checks and remaining device checks. Preserve current owner-approved main-branch README images on any integration.
- Do not change unrelated UI or artwork. Do not publish a release or upload to Play without separate authorization.


### Web selector compact landscape layout (2026-12-27)
- Portrait has four equal columns, landscape eight; rotate while the Web list is active and after switching modes. Existing pinch limits: 2–6 portrait, 2–8 landscape.
- No Back to Player button/arrow in the Web selector; swipe down returns to the player. Search, categories and launch-default-browser behavior remain intact. First heading and search fit the compact top spacing.
