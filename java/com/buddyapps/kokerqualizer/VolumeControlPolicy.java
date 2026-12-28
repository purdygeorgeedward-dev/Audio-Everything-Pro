package com.buddyapps.kokerqualizer;

/** Independent source gain, system volume index math and master-knob readback state. */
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

    /** Remember only a real nonzero master EQ trim, never a player source gain. */
    static final class KnobCompensation {
        private float requested = -1f;
        private int index, min, max;
        void remember(float fraction, int kept, int lower, int upper, float trimDb) {
            if (trimDb == 0f || Float.isNaN(trimDb) || upper <= lower) {
                clear();
                return;
            }
            requested = clampGain(fraction);
            index = kept;
            min = lower;
            max = upper;
        }
        boolean matches(int kept, int lower, int upper, boolean muted) {
            return requested >= 0f && !muted && kept == index && lower == min && upper == max;
        }
        float requested() { return requested; }
        void clear() { requested = -1f; }
    }
}
