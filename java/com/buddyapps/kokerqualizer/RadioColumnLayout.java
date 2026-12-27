package com.buddyapps.kokerqualizer;

/** Radio's two visible column dividers, independent of the playlist/folder widths.
 *  Coordinates and widths are in dp, excluding the row's outer padding. */
final class RadioColumnLayout {
    static final float LEFT_PAD = 4f, RIGHT_PAD = 10f;
    static final float GRID_INSET = 3f;
    private float starDp = 28f;
    private float titleFraction = .56f;

    private static float clamp(float n, float lo, float hi) {
        return Math.max(lo, Math.min(hi, n));
    }

    float[] widths(float width) {
        width = Float.isFinite(width) ? Math.max(0f, width) : 0f;
        float logo = Math.min(44f, width / 3f);
        float minStar = Math.min(24f, width / 3f);
        float minText = Math.min(2f, width / 6f);
        float star = clamp(starDp, minStar, width - logo - 2f * minText);
        float room = Math.max(0f, width - star - logo);
        float title = clamp(room * titleFraction, minText, room - minText);
        return new float[]{star, logo, title, Math.max(0f, room - title)};
    }

    /** Index of the grid line nearest the initial touch, or -1. */
    int dividerAt(float x, float width) {
        if (!Float.isFinite(x) || width <= 0f) return -1;
        float[] w = widths(width);
        float first = Math.abs(x - (w[0] - GRID_INSET));
        float last = Math.abs(x - (w[0] + w[1] + w[2] - GRID_INSET));
        if (Math.min(first, last) >= 22f) return -1;
        return first <= last ? 1 : 3;
    }

    /** Move one visible boundary, preserving the other until the columns meet. */
    void moveDivider(int divider, float x, float width) {
        if (!Float.isFinite(x) || !Float.isFinite(width) || width <= 0f) return;
        float[] w = widths(width);
        float minStar = Math.min(24f, width / 3f);
        float minText = Math.min(2f, width / 6f);
        float star = w[0], titleEnd = star + w[1] + w[2];
        if (divider == 1) {
            star = clamp(x, minStar, Math.max(minStar, titleEnd - w[1] - minText));
            starDp = star;
        } else if (divider == 3) {
            titleEnd = clamp(x, star + w[1] + minText, width - minText);
        } else return;
        float room = width - star - w[1];
        if (room > 0f) titleFraction = clamp((titleEnd - star - w[1]) / room, 0f, 1f);
    }

    String save() {
        return Float.toString(starDp) + ";" + Float.toString(titleFraction);
    }

    void restore(String value) {
        if (value == null) return;
        String[] p = value.split(";", -1);
        if (p.length != 2) return;
        try {
            float star = Float.parseFloat(p[0]), title = Float.parseFloat(p[1]);
            if (!Float.isFinite(star) || !Float.isFinite(title) || star < 0f
                    || title < 0f || title > 1f) return;
            starDp = Math.max(24f, star);
            titleFraction = title;
        } catch (NumberFormatException ignored) { /* retain defaults */ }
    }
}
