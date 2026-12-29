package com.buddyapps.kokerqualizer;

/** Pure length policy for the Equalizer's existing ten-band slider view. */
final class EqPageGeometry {
    private EqPageGeometry() {}

    static int sliderHeight(int width, float density, boolean compactLandscape) {
        float normal = Math.min(width * 0.82f, 400f * density);
        // Preserve the exact portrait measurement. A wide landscape pane gets shorter
        // faders; the minimum preserves the 52dp/44dp label areas and useful travel.
        if (!compactLandscape) return Math.round(normal);
        float shorter = Math.max(176f * density, Math.min(width * 0.56f, 220f * density));
        return Math.round(Math.min(normal, shorter));
    }
}
