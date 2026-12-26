# Default linked bands — December 26, 2026

George requested that Snap Bands default enabled and clarified that this is the existing Link control, which moves adjacent EQ sliders together. Set Settings.linkedBands and the missing-value JSON fallback to true. Preserve an explicitly saved false choice. No change to linked drag math, UI artwork or existing preset curves.

Verified actual EqStore with repository JSON and minimal local Android interface stubs: new installs enabled, old settings missing the key enabled, explicit on and off persist. All eight Earbuds checks also passed after this change. Updated CI regression test for fresh/default and saved false behavior. Device verification pending; no build initiated.
