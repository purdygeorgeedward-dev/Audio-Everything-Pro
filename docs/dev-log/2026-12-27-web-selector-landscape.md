# Web selector landscape and spacing — 2026-12-27

Owner asked for four entries per portrait row and eight per landscape row, no redundant Back to Player button or replacement arrow, and less space above the website list. The existing vertical gesture returns to Now Playing.

- Only the Web selector changes. Removed the large return control, compacted the search field and top spacing, and reduced the first section heading's top inset. Kept artwork, search, section order (Music first), browser launch, permission control, player mode row and navigation gesture.
- Site rows use 4 columns in portrait and 8 in landscape. Initial construction and live configuration changes use the same default policy. The existing pinch gesture still works (range 2–6 portrait, 2–8 landscape). Rotation restores the orientation's default and preserves the currently visible site's row where possible.
- Added 28 section grouping/search/order cases through eight columns and 26 column-default/pinch checks. Device checks: rotate portrait to landscape and back while on a section; see 4/8 entries, no extra back control; scroll both directions and pinch in/out; verify Search and website shortcuts. Android compile and phone QA pending.
- Based on RC8 build 118 plus verified docs-only follow-up. No new build or release started by this change.
