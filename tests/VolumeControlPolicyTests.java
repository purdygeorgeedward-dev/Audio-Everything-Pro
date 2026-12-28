package com.buddyapps.kokerqualizer;

public final class VolumeControlPolicyTests {
    private static int checks;
    private static void check(boolean pass, String label) {
        checks++;
        if (!pass) throw new AssertionError(label);
    }
    public static void main(String[] args) throws Exception {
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
        VolumeControlPolicy.KnobCompensation knob = new VolumeControlPolicy.KnobCompensation();
        check(!knob.matches(7, 0, 15, false), "no phantom initial trim");
        knob.remember(0.8f, 7, 0, 15, 0f);
        check(!knob.matches(7, 0, 15, false), "accepted write uses actual index");
        knob.remember(0.8f, 7, 0, 15, 12f);
        check(knob.matches(7, 0, 15, false), "limited write retains original requested pointer");
        check(knob.requested() == 0.8f, "retained request");
        check(!knob.matches(8, 0, 15, false), "hardware keys invalidate old gain");
        check(!knob.matches(7, 0, 15, true), "external mute invalidates old gain");
        check(!knob.matches(7, 0, 25, false), "route range change invalidates old gain");
        check(!knob.matches(7, 1, 15, false), "new minimum invalidates old gain");
        knob.clear();
        check(!knob.matches(7, 0, 15, false), "clear when leaving media stream");
        knob.remember(0f, 7, 0, 15, -48f);
        check(knob.matches(7, 0, 15, false) && knob.requested() == 0f, "turn to zero old attenuation");
        knob.remember(2f, 7, 0, 15, 12f);
        check(knob.requested() == 1f, "clamped high request");
        knob.remember(0.5f, 2, 2, 2, 12f);
        check(!knob.matches(2, 2, 2, false), "no usable range");
        knob.remember(0.5f, 2, 0, 15, Float.NaN);
        check(!knob.matches(2, 0, 15, false), "reject invalid trim");
        String path = "java/com/buddyapps/kokerqualizer/";
        String page = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(path + "ProPages.java")),
                java.nio.charset.StandardCharsets.UTF_8);
        String view = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(path + "VolumeKnobView.java")),
                java.nio.charset.StandardCharsets.UTF_8);
        check(view.contains("dragValue = nv;\n                    value = nv;\n                    invalidate();"),
                "continuous gesture draws every finger movement");
        check(page.contains("if (stream == AudioManager.STREAM_MUSIC && max > min)")
                && page.contains("EqStore.knobTrimDb(target, kept, max)"), "legacy media trim connected only to music");
        check(page.contains("EqEngine.get(ctx).setVolumeTrimDb(trim)"),
                "legacy actual EQ input gain connected");
        check(page.contains("boolean compensated = media && knobCompensation.matches(current, min, max, muted)")
                && page.contains("if (!compensated) clearKnobCompensation();"), "external changes release compensation");
        check(page.contains("if (snap) {\n                    dragStream = -1;\n                    readKnobFromSystem();"),
                "actual/compensated readback on release, not each drag move");
        System.out.println("Volume control policy: " + checks + " checks passed");
    }
}
