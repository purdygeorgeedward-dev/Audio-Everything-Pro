package com.buddyapps.kokerqualizer;

/** Sizes a row from measured label widths rather than forcing equal cells. */
final class ActionRowWidths {
    private ActionRowWidths() {}

    static int sum(int[] widths) {
        int result = 0;
        for (int width : widths) result += width;
        return result;
    }

    /** Player list tools use the owner's explicit orientation rule. Podcast tabs keep their
     * existing width-based fallback. Landscape tools can wrap at measured minimum widths. */
    static boolean useInline(boolean toolRow, boolean portrait, int[] inlineWidths, int available) {
        return toolRow ? !portrait : sum(inlineWidths) <= available;
    }

    static int toolHeightDp(boolean orientationAware, boolean inline, boolean compact) {
        return orientationAware ? (inline ? 44 : 56) : (compact ? 44 : 56);
    }

    /** Last possible child (exclusive) that fits; an oversized single child gets its own row. */
    static int rowEnd(int[] widths, int start, int available) {
        int end = start;
        int used = 0;
        while (end < widths.length && (end == start || used + widths[end] <= available)) {
            used += widths[end++];
        }
        return end;
    }

    /** Distribute remaining space after each measured minimum; use every available pixel. */
    static int[] allocate(int[] widths, int start, int end, int available) {
        int[] sizes = new int[end - start];
        int minimum = 0;
        for (int i = start; i < end; i++) minimum += widths[i];
        int extra = Math.max(0, available - minimum);
        int assigned = 0;
        for (int i = 0; i < sizes.length; i++) {
            int remaining = sizes.length - i;
            int size = widths[start + i] + extra / remaining;
            if (minimum > available) size = available; // Only possible for a single oversized label.
            sizes[i] = size;
            assigned += size;
            extra = Math.max(0, available - assigned);
            for (int j = start + i + 1; j < end; j++) extra -= widths[j];
        }
        return sizes;
    }
}
