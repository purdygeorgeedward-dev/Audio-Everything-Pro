package com.buddyapps.kokerqualizer;

public final class ActionRowWidthsTests {
    private static int checks;

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }

    // Widths from Roboto Bold measured at 10.5sp (Pillow, 16x oversampling).
    // Actual Android code measures its own scaled paint; these fixture values
    // represent realistic labels instead of equal-width synthetic buttons.
    private static int[] toolWidths(float[] labels, float fontScale, boolean inline) {
        int[] widths = new int[labels.length];
        for (int i = 0; i < widths.length; i++) {
            widths[i] = labels[i] == 0 ? 40 : Math.max(40,
                (int) Math.ceil(labels[i] * fontScale + (inline ? 21 : 8)));
        }
        return widths;
    }

    private static void validateRows(int[] minimums, int width) {
        int seen = 0;
        for (int start = 0; start < minimums.length;) {
            int end = ActionRowWidths.rowEnd(minimums, start, width);
            check(end > start, "must make progress");
            int[] allocated = ActionRowWidths.allocate(minimums, start, end, width);
            check(ActionRowWidths.sum(allocated) == width, "must fill width with no overflow");
            for (int i = start; i < end; i++) {
                check(allocated[i - start] >= Math.min(minimums[i], width),
                    "must retain measured minimum and every action");
                seen++;
            }
            start = end;
        }
        check(seen == minimums.length, "all actions remain reachable");
    }

    public static void main(String[] args) {
        float[][] groups = {
            {0,18.88f,38.26f,22.93f,23.14f,30.34f,52.61f},
            {18.88f,18.05f,30.17f,43.54f,36.85f,52.61f},
            {63.42f,18.88f,52.61f},
            {41.08f,48.46f,24.54f,41.71f,32.11f}
        };
        // Galaxy A26 portrait width ~339dp before app margins and landscape ~734dp.
        // Include smaller phones, split windows and large-text configurations.
        for (int width : new int[]{240, 280, 296, 315, 320, 339, 360, 400, 640, 704, 734, 960}) {
            for (float scale : new float[]{1f, 1.3f, 1.6f, 2f}) {
                for (float[] labels : groups) {
                    int[] inline = toolWidths(labels, scale, true);
                    int[] compact = toolWidths(labels, scale, false);
                    for (boolean portrait : new boolean[]{true, false}) {
                        boolean useInline = ActionRowWidths.useInline(true, portrait, inline, width);
                        check(useInline == !portrait, "tool layout follows orientation even when both styles fit");
                        int[] actual = useInline ? inline : compact;
                        validateRows(actual, width);
                        if (ActionRowWidths.sum(actual) <= width)
                            check(ActionRowWidths.rowEnd(actual, 0, width) == actual.length,
                                "controls must stay in one row when measured labels fit");
                    }
                    check(ActionRowWidths.useInline(false, true, inline, width) == (ActionRowWidths.sum(inline) <= width),
                        "non-tool portrait tabs retain width-based decision");
                    check(ActionRowWidths.useInline(false, false, inline, width) == (ActionRowWidths.sum(inline) <= width),
                        "non-tool landscape tabs retain width-based decision");
                }
            }
        }
        check(ActionRowWidths.sum(toolWidths(groups[0], 1f, true)) > 315,
              "equal inline widths cannot fit the actual portrait playlist labels");
        check(ActionRowWidths.sum(toolWidths(groups[0], 1f, false)) <= 315,
              "portrait playlist stays one single compact row");
        check(ActionRowWidths.sum(toolWidths(groups[1], 1f, false)) <= 315,
              "portrait radio can stay one compact row");
        check(ActionRowWidths.sum(toolWidths(groups[0], 1f, true)) <= 704,
              "landscape playlist can stay inline");
        for (boolean compact : new boolean[]{true, false}) {
            check(ActionRowWidths.toolHeightDp(true, false, compact) == 56, "portrait stacked tools are 56dp tall");
            check(ActionRowWidths.toolHeightDp(true, true, compact) == 44, "landscape inline tools are 44dp tall");
            check(ActionRowWidths.toolHeightDp(false, true, compact) == (compact ? 44 : 56), "other tool controls unchanged");
        }
        System.out.println("ActionRowWidths: " + checks + " checks passed");
    }
}
