package com.buddyapps.kokerqualizer;

/** Relative clockwise rotary motion, shared by Volume and the Advanced controls. */
final class KnobRotation {
    static final float START = 135f;
    static final float SWEEP = 270f;
    private KnobRotation() {}

    static float angle(float x, float y, float cx, float cy) {
        return (float) Math.toDegrees(Math.atan2(y - cy, x - cx));
    }

    static float delta(float previous, float current) {
        float d = current - previous;
        if (d > 180f) d -= 360f;
        if (d < -180f) d += 360f;
        return d;
    }

    static float adjust(float value, float min, float max, float delta) {
        return Math.max(min, Math.min(max, value + delta / SWEEP * (max - min)));
    }
}
