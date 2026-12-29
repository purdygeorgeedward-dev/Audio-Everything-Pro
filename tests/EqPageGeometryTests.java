package com.buddyapps.kokerqualizer;

public final class EqPageGeometryTests {
    private static int checks;
    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        float[] densities = {0.75f, 1f, 1.5f, 2f, 2.625f, 3f, 3.5f, 4f};
        for (float d : densities) {
            for (int dp = 120; dp <= 1100; dp += 5) {
                int w = Math.round(dp * d);
                int portrait = EqPageGeometry.sliderHeight(w, d, false);
                int land = EqPageGeometry.sliderHeight(w, d, true);
                check(portrait == Math.round(Math.min(w * .82f, 400f * d)), "portrait height changed");
                check(land <= portrait, "landscape grew");
                check(land <= Math.round(220f * d), "landscape cap");
                if (dp >= 250) {
                    check(land < portrait, "wide landscape must shorten");
                    check(land - Math.round(96f * d) >= Math.round(79f * d), "fader travel");
                }
                if (dp >= 315 && dp <= 400) {
                    check(land <= Math.round(portrait * .71f), "phone pane not compact");
                }
                check(EqPageGeometry.sliderHeight(w, d, false) == portrait, "rotation restores portrait");
            }
        }
        System.out.println("EqPageGeometryTests: " + checks + " checks passed");
    }
}
