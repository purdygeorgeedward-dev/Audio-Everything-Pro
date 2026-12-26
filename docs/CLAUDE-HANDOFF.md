# Claude handoff: Audio Everything Pro

1. **Questions are not instructions.** Answer questions without changing code, behavior, settings, assets, or build and release state unless the owner separately directs the change.

**Current direction (2026-12-26):** Use `dot/aepro-next-fixes`; RC-7 code 117 is the owner-authorized candidate. See [developer handoff](DEVELOPER_HANDOFF.md) and [regression checklist](AEPRO_REGRESSION_CHECKLIST.md). Preserve the single original player mode row, and scroll the full page until that same row sits at the top of the chosen selector. Podcast transport steps backward 15s / forward 30s within the current episode. Current owner decisions supersede the historical details below.

Historical snapshot: 18 December 2026

**21 December 2026:** main fast-forwarded to beta.61 (code 108), the Play readiness build: privacy policy link in the app, Web deck brand logos removed (names only), store assets in store/. What is left before upload is the owner's Play Console work, listed in [PLAY_READINESS_2026-12-21.md](PLAY_READINESS_2026-12-21.md). App code now lives on main again; release branches mark each build.

## Source and delivery
[Repository](https://github.com/purdygeorgeedward-dev/Audio-Everything-Pro). <!-- 2026-12-18 old: Use a named release/review branch, not main, for the current app. -->
As of 18 December 2026 7:40 PM MST, main holds the current app code: beta.53 plus the media-only Now Playing volume slider (`a456042`) and the localization notes. Build from main. [Beta .51 CI](https://github.com/purdygeorgeedward-dev/Audio-Everything-Pro/actions/runs/50245391644) produced signed APK and AAB from `6570e8a2d6e8a4b8cece1ad927a72e44e8daf281`; [separate .51 release notes](https://github.com/purdygeorgeedward-dev/Audio-Everything-Pro/blob/6570e8a2d6e8a4b8cece1ad927a72e44e8daf281/docs/releases/v1.0.0-beta.51.md). The latest approved review source is `fix/aep50-phone-refinements` at `1efdda32677ce240d4d5fdeb6feecbdf82ff3200`: modest inner metallic bevel refinement in `ProPlayerViews.RecessedScreen`, with color and shading following the edge instead of a thick black outline. George approved the more subtle preview.

For the follow-up build, see [beta .52 CI](https://github.com/purdygeorgeedward-dev/Audio-Everything-Pro/actions/runs/50302037427) and [its separate release notes](https://github.com/purdygeorgeedward-dev/Audio-Everything-Pro/blob/482eb82216cdb77af3275c247fff6cf3bcedbc6e/docs/releases/v1.0.0-beta.52.md). A CI link is not a public release.

## Preserve these decisions
- One main player only, even when a podcast is already playing. Category buttons switch player mode in place; selection belongs to the lower decks. Podcast episode long-press offers streaming/download without fighting pinch zoom; prioritize episode artwork with show art as fallback.
- Cover art stays square. Leave normal and stage 2 geometry alone. In max, collapse the top and take the art to the edges without an artwork frame; leave the analyzer visible, anchored above the timeline, with no dead gap. Keep the analyzer's own outline and height; don't add a second frame. Keep the idle note in its own small recessed display, off bare metal.
- Tape-deck labels, all caps: RWD, PAUSE, PLAY, FFW, STOP. Keep placement/icons consistent and show labels before playback. Web/podcasts use RWD and FFW for previous/next item (if supported), not 10/30-second seeks. Timeline is for position. Narrow the visible and touchable timeline with a scroll margin; no unrelated seek/navigation redesign. Reserve a right-side scroll lane by the EQ. Keep practical accent-color halos that do not spill into adjacent buttons or clip at the timeline.
- Radio: station plus current artist and track when supplied; artist first and largest, channel small upper left and station upper right. Clean ad markers/internal URLs. Web sites are media links in a separate panel, not mixed with podcasts or radio; no visible category headers. Use scalable favicons on black, pinch to zoom, open in the default browser. George requested 100 links; the known deck has fewer, so don't mark that complete.
- Room noise: fix mic start after permission; selectable 3/6/10/15/20 seconds, default 6. Note that it targets steady noise such as fan hum, not random sounds. Missing-cover lookup defaults on for fresh installs and the toggle should persist, including after leaving Settings. Localization work is in the repository workbook; native review and RTL fit remain open.

## Build and device checks
Manual builds on request, not on every push. Make separate release docs; a failed build does not increment the release number. Build and public release are separate. On the Galaxy, verify the three art states, analyzer position and edge shading, podcast playback without a mini-player, stable playback controls, radio metadata, scroll-near-timeline behavior and room capture. Compilation/CI is not a phone test.
