package com.buddyapps.kokerqualizer;

/** Shared source-row geometry for the Player's single freely scrolling page. */
final class PlayerPageGeometry {
    private PlayerPageGeometry() {}

    // Landscape is measured after system insets, not by raw screen width.
    static boolean useLandscapePanes(boolean landscape, boolean expandedList, int width, float density) {
        return landscape && !expandedList && density > 0f && width >= Math.round(600f * density);
    }

    static int landscapeDisplayWidth(int width, int gap) {
        return Math.round(Math.max(0, width - Math.max(0, gap)) * .37f);
    }

    static int landscapeHeaderWidth(int width, int sideMargins) {
        return Math.round(Math.max(0, width - Math.max(0, sideMargins)) * .44f);
    }

    /** Natural Now Playing controls may exceed a short viewport; preserve their height. */
    static int playerHeight(int viewport, int naturalMinimum) {
        return Math.max(Math.max(0, viewport), Math.max(0, naturalMinimum));
    }

    /** Use player height for scroll travel, viewport height for visible selector space. */
    static int selectorOffset(int viewport, int retainedModeTail) {
        int h = Math.max(0, viewport);
        return h - Math.max(0, Math.min(h, retainedModeTail));
    }

    static int clampOffset(int current, int max) {
        return Math.max(0, Math.min(current, Math.max(0, max)));
    }

    /** Explicit mode selection stays pinned after remeasurement; free-scrolled offsets stay free. */
    static int layoutOffset(int current, int max, boolean selectorPinned) {
        return selectorPinned ? Math.max(0, max) : clampOffset(current, max);
    }

    /** The shared row belongs to both ends, so compare relative to the usable travel distance. */
    static int screenAt(int offset, int max, int previousScreen) {
        if (max <= 0) return previousScreen;
        return clampOffset(offset, max) > max / 2 ? 1 : 0;
    }
}
