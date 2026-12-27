# Player spectrum full-screen
Owner request: tap the live player analyzer to expand it like artwork; tap or Android Back closes. Expanded view shows song title, artist, real BPM when known, and frequency labels. The normal EQ and Volume analyzers are unchanged.

- Expanded view fills the player content area and hides its app header/tab/collapse chrome; system navigation remains available.
- The same spectrum renderer and existing visualizer feed are reused. No new artwork, engine, audio session or capture pipeline is created. The FFT callback publishes only read-only capture geometry for the logarithmic frequency ticks.
- Metadata is from the current local track, radio Now Playing information or external media session; unknown metadata/BPM stays absent. Existing FileTempo and LiveTempo provide BPM. This is an estimate, not a fabricated label.
- Device regression: tap normal player spectrum with audio permission; check dancing bars, title/artist, BPM only when actually known, ascending frequency labels; tap any part or Android Back to close. Check portrait/landscape, rotation, paused and track changes, radio, local and external music, permission request, and return to normal player without altered controls or folded-header preference. Check EQ/Volume untouched. Verify no duplicate analyzer overlays.

Integration decision pending: the previous tap opened Butterchurn. Its implementation is unchanged; the owner has been asked how to retain access to it before this branch is integrated. Do not build this draft before that decision.

Verification: 818 source and modeled frequency-axis checks passed (entry point, Android Back routing, live feed, metadata, no Web constructor changes; four capture rates, six FFT sizes, four screen widths). This is not an Android compile or device test.
