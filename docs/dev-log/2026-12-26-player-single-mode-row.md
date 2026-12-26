# 2026-12-26 — One shared Player mode row

## Report and approved behavior

George's screenshot showed two identical rows of Playlist, Folders, Radio, Web, Settings and Podcasts buttons simultaneously while the page was scrolled between Now Playing and its selector. The owner clarified that the intended design is one continuous scrolling page: each mode button opens its selector by scrolling the full page until the original buttons are positioned at the top, with the selector beneath. He explicitly requested correction. No artwork, additional mode controls, or new interaction model.

## Correction

- `ProPlayerPage` creates exactly one `SubTabBar` in the existing Now Playing bottom controls. The list/selector duplicates are removed; all six original IDs, direct mode actions and the original selected-state renderer remain, including the previously staged 1 dp spacing.
- `TwoScreenPager` measures Now Playing at one viewport, then measures the selector to the viewport minus the retained original row and its existing bottom frame padding/margin. Its end scroll offset is precisely that remaining height, i.e. the old row's top; the selector fits below it including the bottom toolbar. Tapping any mode, including the already-selected mode, positions the full page at that offset.
- Free scroll and fling between endpoints, nested-list priority, Now Playing return/Back/chevron navigation, full-screen selector, playback and podcast destination routes remain. Explicit endpoint positioning remains pinned across header/full-screen/viewport changes; free-scroll intermediate positions remain free.
- Removed the redundant empty-player “Tap Add” instruction; the “nothing playing” state title and actual Add action remain.

## Verification

- `tests/PlayerPageGeometryTests.java` uses the actual `PlayerPageGeometry` logic and checks single mounting, all routing/anchor bindings, measured selector height, drag/fling bound and original row state updates. Ran locally with JDK: **477 assertions passed**, including narrow/landscape/split and large screen heights, density scaling, pinned resize, intermediate scroll offsets, missing duplicate and lower-selector reachability model. Wired the same test into existing CI.
- JDK compiler parser accepted `ProPlayerPage.java`, `TwoScreenPager.java`, `PlayerPageGeometry.java` and `PlayerPageGeometryTests.java`.
- No Android APK/AAB built or released. Galaxy A26 still needs actual visual and touch verification: all six mode taps, intermediate freely scrolled offsets (exactly one row), Podcast route and return, lower controls/toolbar reachable, header fold, fullscreen open/Done and portrait/landscape resize. Verify no unrelated changes.

This supersedes the duplicate-row implementation recorded in the December 25 selector navigation log.
