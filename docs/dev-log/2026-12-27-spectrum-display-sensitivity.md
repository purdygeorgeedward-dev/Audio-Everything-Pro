# Spectrum display sensitivity (December 27, 2026 MST)

Owner reports the analyzer stays low in its display area and approved a display-only adjustment.

The Android capture deliberately uses AS_PLAYED to preserve real waveform/clipping readings. The FFT mapping reaches full scale at about magnitude 78; examples of magnitudes 6, 10 and 20 map to roughly 41%, 52% and 68% before view-level smoothing/interpolation. The segmented spectrum therefore often occupies only a fraction of its display. Exact Galaxy A26 FFT samples were not collected.

SpectrumDisplaySensitivity works on the SpectrumBarsView's private target array after interpolation and existing texture. It moves toward 94% peak height for sustained ordinary music, rises gradually (650 ms time constant, bounded 2.7x), drops excess gain immediately when a louder peak arrives, and does not normalize tiny FFT noise. Stale frames and clears reset the gain. The same scale applies to all bands, preserving their relative shape; static preset diagrams, advanced waveform, VU, clipping/Tap Trim, source/system gain and actual DSP remain unchanged. Segment count and peak marker respect usable height, including compact panels.

Verification: 19 Java source-mode policy and entry-point checks passed; existing 38 Web handoff checks remain passing. CI registers the new test suite. Real music on Galaxy A26 and visual QA are still required. Build 121 had not been dispatched before this correction, so both fixes are included in the same prepared candidate.
