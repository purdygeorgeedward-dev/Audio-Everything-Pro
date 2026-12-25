# 2026-12-25 — Advanced controls use the Player's metal style

Owner: “Those knobs aren't as good as our volume knob. They're awkward to twiddle.” Then approved matching the Advanced screen to the existing Player style while retaining the existing controls, functionality, and artwork.

- Extracted the existing Volume knob face into `SteelDialFace`. The large Volume dial still uses the same proportions, original steel artwork, arc, ticks and endpoint labels. All six Advanced dials use that same face at compact size, with their existing title, formatted readout, and bipolar center arc where applicable.
- Both Volume and Advanced dials use the same relative clockwise/counterclockwise angle arithmetic (`KnobRotation`), with 270-degree full travel and wraparound handling. Advanced dials preserve the existing double-tap reset, center detent, haptic ticks, accessibility range, lock behavior, undo and commit callbacks. A small center dead zone prevents angle jumps, and refreshes no longer rewrite a dial while it is being turned.
- Reused the existing Pro metal frames, raised buttons/soft outer halo, fonts and warm colors for the Advanced header, return button, visualizer card, preset controls, EQ toolbar, tilt and morph panels, mastering rack, and bottom controls; preserve the preset-color picker and specialized controls and labels. Use the application accent by default. No images, layout mockups, or assets created/replaced. No control removed or DSP parameter changed.
- The owner separately reported that Android's legacy 3D Virtualizer produces no audible effect on his A26. This cosmetic and gesture change does not claim to resolve that DSP behavior.

## Verification

JDK parser accepted all 17 Java source/test files; the actual standalone `KnobRotationTests` passed 17 cases (angle axes, wrap, no movement, both directions, unipolar/bipolar ranges, endpoints and multi-step travel). No Android APK or AAB build was requested or launched. Device checks remain: knob rotation and direct touch, double-tap reset, lock/undo, short-screen sizing, accent changes, and all existing Advanced controls.
