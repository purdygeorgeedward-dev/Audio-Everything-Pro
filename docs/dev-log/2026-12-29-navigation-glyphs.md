# Navigation glyphs and landscape player controls — December 29, 2026 (MT)

Owner reports (build 123): top and bottom row icons are too small; make buttons taller only when needed. Landscape screenshot confirms the transport and source buttons are still stacked, contrary to the approved orientation rule.

- Preserve existing four top navigation glyphs, six source glyphs and all text/action IDs. Increase nominal top stacked glyph 21→27dp, inline 24→30dp when it fits; retain the existing adaptive stacked/inline decision. Stacked top row is at least 58dp (was 48); inline remains at least 48dp. Reserve caption/underline space using measured font metrics.
- Six source buttons use larger nominal 26dp glyphs (was 20dp), stacked in portrait with a 58dp metal face (was 51dp), inline icon-left and label-right with a 44dp minimum metal face in landscape, preserving gap, glow, and shared mode row.
- The five labeled Now Playing transport buttons retain the portrait arrangement/56dp height and switch to a centered icon-left/label-right 44dp height in landscape. Recalculate height in measurement so rotation without activity recreation works. Compact non-Now Playing buttons and all playback listeners remain unchanged.
- No replacement icons, artwork, playback routing, analyzer, volume, media handling or feature changes.

Based on the entire build-123 cumulative branch, parent 4c920122284280b658744e6d8f00332a66aa58be. Modeled 7,644 width/density/font-size/orientation cases; 10,257 assertions passed, including byte-for-byte touch/routing guards and geometry. Real Android compilation and Galaxy portrait/landscape verification remain pending. Check both modes with header shown/hidden, every control, rotate in both directions, and selector paging; no overlap, clipped labels/glyphs, or missing button actions.
