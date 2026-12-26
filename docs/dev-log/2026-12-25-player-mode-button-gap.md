# Player mode button spacing — 2026-12-25

George requested a sliver of space between the little mode buttons in the player. The shared `SubTabBar` now draws a 1 dp gap between adjacent raised metal faces in both Now Playing and the selector. Outer margins, 51 dp face height, equal touch cells, icon and label centers, original drawable artwork, and existing selected-state glow behavior are unchanged. Text fitting accounts for the slightly narrower faces. No new graphics.

Verification: 432 modeled face/tap checks across eight viewport widths and nine density factors (including 3.1875 on Galaxy A26) passed; original touch handler unchanged. Phone visual verification remains pending. RC6 build116 was already running from the preceding commit when this fix was requested; include this change in the next explicitly authorized build.
