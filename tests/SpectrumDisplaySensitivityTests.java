package com.buddyapps.kokerqualizer;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

public final class SpectrumDisplaySensitivityTests {
    private static int count;
    private static void check(boolean result, String name) {
        if (!result) throw new AssertionError(name);
        count++;
    }
    private static float[] frame(SpectrumDisplaySensitivity display, long time, float... values) {
        float[] data = values.clone();
        display.apply(data, time);
        return data;
    }
    private static float[] sustained(SpectrumDisplaySensitivity display, long initial, int step, long duration, float... raw) {
        float[] out = null;
        for (long t = initial; t <= initial + duration; t += step) out = frame(display, t, raw);
        return out;
    }
    private static boolean near(float x, float y, float delta) {
        return Math.abs(x-y) <= delta;
    }
    public static void main(String[] args) throws Exception {
        SpectrumDisplaySensitivity d = new SpectrumDisplaySensitivity();
        float[] calm = sustained(d, 0, 50, 3000, .4f, .2f, .1f, 0f);
        check(calm[0] > .90f && calm[0] <= .94f, "normal music fills most of analyzer");
        check(near(calm[1], calm[0] / 2f, .0001f), "relative frequency shape preserved");
        check(near(calm[2], calm[0] / 4f, .0001f), "same gain on every frequency");
        check(calm[3] == 0f, "zero frequency stays zero");
        check(d.gain() > 2f && d.gain() <= SpectrumDisplaySensitivity.MAX_GAIN, "gain bounded");
        float[] loud = frame(d, 3050, .99f, .5f);
        check(near(loud[0], .99f, .0001f) && near(loud[1], .5f, .0001f), "loud transient removes extra gain instantly");
        check(d.gain() == 1f, "no compressed flat-top caused by prior boost");
        float[] afterLoud = frame(d, 3100, .4f, .2f);
        check(afterLoud[0] < .5f && d.gain() > 1f, "quiet gain recovers gradually");
        float[] silence = sustained(d, 3150, 50, 1000, 0f, 0f);
        check(silence[0] == 0f && silence[1] == 0f && d.gain() == 1f, "silence stays dark and resets boost");
        float[] noise = sustained(d, 4200, 50, 2000, .10f, .07f, 0f);
        check(near(noise[0], .10f, .0001f) && d.gain() == 1f, "tiny FFT noise not normalized");
        float[] veryQuiet = sustained(d, 6250, 50, 2000, .18f, .09f);
        check(veryQuiet[0] < .50f && veryQuiet[0] > .18f, "gentle sensitivity at quiet gate");
        d.reset();
        float[] fast = sustained(d, 0, 25, 2000, .4f);
        d.reset();
        float[] slow = sustained(d, 0, 100, 2000, .4f);
        check(near(fast[0], slow[0], .001f), "frame-rate independent");
        d.reset();
        sustained(d, 0, 50, 2000, .4f);
        check(near(frame(d, 4000, .4f)[0], .4f, .0001f), "stale frames reset sensitivity");
        check(near(frame(d, 3000, .4f)[0], .4f, .0001f), "clock rollback resets sensitivity");
        d.reset();
        check(near(frame(d, 0, .4f)[0], .4f, .0001f), "explicit reset removes prior gain");
        float[] invalid = frame(d, 50, Float.NaN, Float.POSITIVE_INFINITY, -1f, 1.3f);
        check(invalid[0] == 0 && invalid[1] == 0 && invalid[2] == 0 && invalid[3] == 1, "finite bounded display");
        // Confirm the actual segmented spectrum uses its private interpolated copy, not src.
        String view = new String(Files.readAllBytes(Paths.get("java/com/buddyapps/kokerqualizer/SpectrumBarsView.java")), StandardCharsets.UTF_8);
        check(view.contains("sensitivity.apply(target, lastDataMs)") && !view.contains("sensitivity.apply(src"), "display-only wiring");
        check(view.contains("sensitivity.reset()"), "clear resets visualization sensitivity");
        check(view.contains("float y1 = bottom - (pk - 1) * (seg + gap)"), "peak stays inside full-height panel");
        System.out.println("SpectrumDisplaySensitivityTests: " + count + " passed");
    }
}
