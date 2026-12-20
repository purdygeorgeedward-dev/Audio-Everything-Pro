# Room-noise experiment: raw microphone waveform

**Rule #1: Questions are not instructions.**

December 19, 2026 (El Paso) · Dot · Source only; no version bump or Android build.

The fan test reported no steady hum and showed an empty graph because the only trace depended on a valid periodic profile. Show the actual PCM returned by the microphone as a separate, fixed-scale min/max waveform, updated during recording and retained after capture, including partial captures. Report captured digital silence separately from no samples, and show the digital peak for a nonzero signal. A new capture resets the display. Only the in-memory envelope is retained for the dialog; no recording is saved or exported. The profile and inverse phase plot still appear only for an accepted profile; detection, cancellation output, and safety limits are unchanged.

Java noise tests passed, covering captures without samples, complete silence, positive and negative peaks, full scale, partial and uneven buffers, immutable snapshots, a quiet signal, and broadband noise rejected by the analyzer. Android check pending: put the phone next to the same fan, record and verify that the raw trace and level remain visible even if the app reports no profile. Try a quiet recording and Stop midway as controls.
