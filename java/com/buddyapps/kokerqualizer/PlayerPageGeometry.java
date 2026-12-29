package com.buddyapps.kokerqualizer;

/** Shared source-row geometry for the Player's single freely scrolling page. */
final class PlayerPageGeometry {
    private PlayerPageGeometry() {}

    // Landscape is measured after system insets, not by raw screen width.
    static boolean useLandscapePanes(boolean landscape, boolean expandedList, int width, float density) {
        return landscape && !expandedList && density > 0f && width >= Math.round(600f * density);
    }

    /** Reclaim the former inter-pane gutter for artwork only; right deck width stays exact. */
    static int landscapeDisplayWidth(int width, int formerGap) {
        int w = Math.max(0, width);
        int reclaimed = Math.min(w, Math.max(0, formerGap));
        return Math.round((w - reclaimed) * .37f) + reclaimed;
    }

    static int landscapeHeaderWidth(int width, int sideMargins) {
        return Math.round(Math.max(0, width - Math.max(0, sideMargins)) * .44f);
    }

    /** Natural Now Playing controls may exceed a short viewport; preserve their height. */
    static int playerHeight(int viewport, int naturalMinimum) {
        return Math.max(Math.max(0, viewport), Math.max(0, naturalMinimum));
    }

    /** A split right deck uses its natural content height, revealing the picker below it. */
    static int compactPlayerHeight(int naturalMinimum) {
        return Math.max(0, naturalMinimum);
    }

    /** Normal source selection keeps the shared row at the top; a further swipe can hide it. */
    static int maxScroll(int playerHeight, int modeTail, boolean compact) {
        return compact ? Math.max(0, playerHeight) : selectorOffset(playerHeight, modeTail);
    }

    static int pickerHeight(int viewport, int modeTail, boolean compact) {
        return compact ? Math.max(0, viewport) : selectorOffset(viewport, modeTail);
    }

    /** Same compact icon/caption face calculation in either orientation. */
    static int stackedFaceHeight(float density, float iconDp, float labelHeightPx,
                                 float paddingAndGapDp, float minDp) {
        return (int) Math.ceil(Math.max(minDp * density,
                (iconDp + paddingAndGapDp) * density + Math.max(0f, labelHeightPx)));
    }

    /** Owner: slightly larger landscape source buttons, not the transport or portrait. */
    static int sourceRowExtraHeight(float density, boolean landscape) {
        return landscape ? Math.round(6f * density) : 0;
    }

    /** Reclaim at most 6dp per side for the source row, leaving a 6dp frame gutter. */
    static int sourceRowSideExpansion(float density, boolean landscape, int framePadding) {
        return landscape ? Math.min(Math.round(6f * density),
                Math.max(0, framePadding - Math.round(6f * density))) : 0;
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
