package com.buddyapps.kokerqualizer;

public final class VolumeControlPolicyTests {
    private static int checks;
    private static void check(boolean pass, String label) {
        checks++;
        if (!pass) throw new AssertionError(label);
    }
    public static void main(String[] args) {
        for (int min : new int[]{0, 1, 2, 4}) for (int max : new int[]{5, 7, 15, 25}) {
            for (int index = min; index <= max; index++) {
                float fraction = VolumeControlPolicy.fraction(index, min, max, false);
                check(VolumeControlPolicy.index(fraction, min, max) == index, "exact real step");
                check(VolumeControlPolicy.fraction(index, min, max, true) == 0f, "muted");
            }
            check(VolumeControlPolicy.index(-1f, min, max) == min, "clamp low");
            check(VolumeControlPolicy.index(2f, min, max) == max, "clamp high");
        }
        check(VolumeControlPolicy.index(0.5f, 2, 2) == 2, "fixed index");
        check(VolumeControlPolicy.fraction(2, 2, 2, false) == 1f, "fixed audible");
        check(VolumeControlPolicy.fraction(0, 0, 0, false) == 0f, "fixed silent");
        check(VolumeControlPolicy.restoreGain(0.35f) == 0.35f, "restore previous gain");
        check(VolumeControlPolicy.restoreGain(0f) == 0.7f, "restore legacy mute");
        check(!VolumeControlPolicy.muted(0.35f), "audible");
        check(VolumeControlPolicy.muted(0f), "muted");
        System.out.println("Volume control policy: " + checks + " checks passed");
    }
}
