package com.buddyapps.kokerqualizer;

/**
 * Bounded automatic sensitivity for the decorative spectrum only.
 * It operates on the view's private interpolated copy, never the engine's bars,
 * waveform, gain or clipping measurements.
 */
final class SpectrumDisplaySensitivity {
    static final float TARGET_PEAK = 0.94f;
    static final float MAX_GAIN = 2.7f;
    private static final float QUIET_START = 0.12f;
    private static final float QUIET_END = 0.26f;
    private static final double RISE_MS = 650.0;
    private static final long STALE_MS = 600L;
    private long lastMs = -1L;
    private float gain = 1f;

    void reset() {
        gain = 1f;
        lastMs = -1L;
    }

    float gain() { return gain; }

    void apply(float[] privateBars, long nowMs) {
        if (privateBars == null || privateBars.length == 0) return;
        float peak = 0f;
        for (int i = 0; i < privateBars.length; i++) {
            float v = clamp(privateBars[i]);
            privateBars[i] = v;
            peak = Math.max(peak, v);
        }
        long elapsed = lastMs < 0 ? 0L : nowMs - lastMs;
        if (lastMs < 0 || elapsed < 0 || elapsed > STALE_MS) {
            gain = 1f;
            elapsed = 0L;
        }
        lastMs = nowMs;
        // Near silence (including tiny quantized FFT bins) is never normalized to full scale.
        float gate = clamp((peak - QUIET_START) / (QUIET_END - QUIET_START));
        float maximum = peak <= 0f ? 1f
                : Math.max(1f, Math.min(MAX_GAIN, TARGET_PEAK / peak));
        float desired = 1f + (maximum - 1f) * gate;
        // Immediately remove excess visual gain at a louder peak. Build gain gradually
        // for sustained quieter music, independent of the waveform/FFT callback rate.
        if (desired < gain) gain = desired;
        else gain += (desired - gain) * (float) (1.0 - Math.exp(-elapsed / RISE_MS));

        for (int i = 0; i < privateBars.length; i++) privateBars[i] = clamp(privateBars[i] * gain);
    }

    private static float clamp(float value) {
        return Float.isNaN(value) || Float.isInfinite(value) ? 0f : Math.max(0f, Math.min(1f, value));
    }
}
