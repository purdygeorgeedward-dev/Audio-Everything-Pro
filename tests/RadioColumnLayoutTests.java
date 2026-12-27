package com.buddyapps.kokerqualizer;

public final class RadioColumnLayoutTests {
    private static int passed;
    private static void check(String label, boolean condition) {
        if (!condition) throw new AssertionError(label);
        passed++;
    }
    private static void near(String label, float actual, float expected) {
        check(label + ": " + actual + " != " + expected, Math.abs(actual - expected) < .01f);
    }
    private static float end(float[] w) { return w[0] + w[1] + w[2]; }
    private static void valid(RadioColumnLayout layout, float width) {
        float[] w = layout.widths(width);
        for (float v : w) check("finite and nonnegative", Float.isFinite(v) && v >= 0);
        near("fills available width", w[0]+w[1]+w[2]+w[3], width);
    }
    public static void main(String[] args) {
        RadioColumnLayout layout = new RadioColumnLayout();
        float width = 300;
        float[] w = layout.widths(width);
        near("star center moved 7dp left", RadioColumnLayout.LEFT_PAD + w[0]/2, 18);
        near("logo stays 44dp", w[1], 44);
        near("location default distribution", w[3], (width-w[0]-w[1])*.44f);
        check("first visible divider hit", layout.dividerAt(w[0]-3, width) == 1);
        check("second visible divider hit", layout.dividerAt(end(w)-3,width) == 3);
        check("middle of station is not a divider", layout.dividerAt(w[0]+w[1]+w[2]/2,width) == -1);
        check("vertical gesture scrolls", PlaylistColumnLayout.dragAxis(8, 25, 5) == -1);
        check("horizontal drag resizes", PlaylistColumnLayout.dragAxis(25, 8, 5) == 1);
        check("tap stays a tap", PlaylistColumnLayout.dragAxis(2, 2, 5) == 0);
        float oldEnd = end(w);
        layout.moveDivider(1, 24, width);
        near("first can move left of default", layout.widths(width)[0], 24);
        near("other boundary stays", end(layout.widths(width)), oldEnd);
        layout.moveDivider(1, 48, width);
        w = layout.widths(width);
        near("first moves", w[0],48);
        near("other boundary stays",end(w),oldEnd);
        near("logo unchanged",w[1],44);
        layout.moveDivider(3, 210, width);
        w = layout.widths(width);
        near("second moves",end(w),210);
        near("first stays",w[0],48);
        RadioColumnLayout restored = new RadioColumnLayout();
        restored.restore(layout.save());
        float[] r = restored.widths(width);
        for (int i=0;i<w.length;i++) near("saved widths",r[i],w[i]);
        near("rotation keeps star size",restored.widths(660)[0],48);
        for (String invalid : new String[]{"", "NaN;.5", "32;Infinity", "-2;.3", "a;b", "32;1.1"}) {
            restored.restore(invalid);
            near("invalid prefs don't change widths",restored.widths(width)[0],48);
        }
        for (float size : new float[]{0, 1, 5, 20, 40, 80, 120, 180, 240, 280, 300, 339, 400, 660, 1000}) {
            valid(restored,size);
            RadioColumnLayout x = new RadioColumnLayout();
            x.moveDivider(1, 10000f, size);
            valid(x,size);
            x.moveDivider(3, -10000f, size);
            valid(x,size);
            x.moveDivider(1, -10000f, size);
            x.moveDivider(3, 10000f, size);
            valid(x,size);
        }
        System.out.println("RadioColumnLayoutTests: " + passed + " assertions passed");
    }
}
