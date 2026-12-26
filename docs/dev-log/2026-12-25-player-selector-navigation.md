# 2026-12-25 — Keep player mode selectors visible

**Superseded implementation, 2026-12-26:** The duplicate-row approach below was incorrect. See [One shared Player mode row](2026-12-26-player-single-mode-row.md) for the owner-clarified single-row page anchor.

Owner approved the supplied Radio selector reference: all six player buttons remain above the current selector and switch directly between Playlist, Folders, Radio, Web, Settings and Podcasts. The selected button continues to use the existing artwork and highlight. Returning to Now Playing uses the upward chevron; the top header folding behavior remains on Now Playing and the other main tabs. Existing selector fullscreen/Done behavior remains intact.

Implementation: construct an identical source bar on each of the two existing player surfaces using the same button renderer, labels, icons, and IDs. Synchronize selection and accent between them. Each button opens the lower selector directly, including the existing dedicated podcast route. Preserve the prior Player-tab entry into Now Playing, swipe navigation, Back, expanded list actions, and playback routing. The selector chevron now returns to Now Playing instead of folding the header. No artwork changed. No build or release authorized for this change.

Verification: parsed both changed Java files with the JDK compiler parser (syntax-only, no APK compilation), checked all six mode IDs are present and share one listener, selection and accent stay synchronized, and direct selector navigation pins the second pager surface. Android layout, actual touch behavior, transition from/to Podcasts, header chevron, fullscreen list, and rotation need phone testing after the owner explicitly requests a build.
