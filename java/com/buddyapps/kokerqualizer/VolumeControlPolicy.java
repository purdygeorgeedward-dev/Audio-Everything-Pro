package com.buddyapps.kokerqualizer;

/** Independent source gain and system volume index math; no synthetic gain compensation. */
final class VolumeControlPolicy {
    private VolumeControlPolicy() {}
    static boolean usesSystemMedia(boolean showingExternal, boolean webMode) {
        return showingExternal || webMode;
    }
    static float clampGain(float v) { return Float.isNaN(v) ? 0f : Math.max(0f, Math.min(1f, v)); }
    static boolean muted(float gain) { return gain <= 0.001f; }
    static float restoreGain(float remembered) {
        float gain = clampGain(remembered);
        return muted(gain) ? 0.7f : gain;
    }
    static int index(float fraction, int min, int max) {
        if (max <= min) return min;
        return min + Math.round(clampGain(fraction) * (max - min));
    }
    static float fraction(int current, int min, int max, boolean muted) {
        if (muted) return 0f;
        if (max <= min) return max > 0 ? 1f : 0f;
        return clampGain((current - min) / (float)(max - min));
    }
}
