# Player list toolbar orientation correction

2026-12-27, owner-approved following RC12 phone screenshots.

## Scope

- Playlist, Folders and Radio bottom toolbar buttons use the original stacked icon-over-title presentation in portrait (56 dp) and inline icon-next-to-title presentation in landscape (44 dp).
- Measured minimum widths remain based on actual label paint. Extra width is distributed; if needed the row wraps instead of hiding a control. The landscape choice no longer depends on whether the portrait widths happen to fit.
- Existing icons, titles, buttons, selection states, click handlers, border treatment and playlist/folder/radio functionality are unchanged. Podcast discovery tabs retain their previous width-based policy.
- The orientation change invalidates cached child measurement; no audio, gain, analyzer, playback, artwork, or volume changes in this portion.

## Verification

- ActionRowWidthsTests: 4,497 assertions, including both orientations over 12 viewport widths and four font scales, no hidden actions, usable minimum allocations and unchanged non-tool row behavior.
- PlayerPageGeometryTests: 1,659 assertions, including source wiring, orientation-specific height, footer/full-screen/scroll/podcast regressions.
- SelectorFrameGeometryTests: 2,025 assertions; frame clearance now models the 56 dp portrait and 44 dp landscape footer.
- Local JVM checks passed. Android compilation and actual visual/touch verification on Galaxy A26 remain required before calling the UI verified on-device.
