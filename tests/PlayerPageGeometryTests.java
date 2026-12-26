package com.buddyapps.kokerqualizer;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/** Geometry and source-mount regressions for one actual source row in the Player. */
public final class PlayerPageGeometryTests {
    private static int assertions;

    private static void check(String message, boolean ok) {
        if (!ok) throw new AssertionError(message);
        assertions++;
    }

    public static void main(String[] args) throws Exception {
        // DP profiles converted to pixels for narrow phones, landscape, tablets and split windows.
        for (int hDp : new int[]{200, 296, 360, 480, 600, 720, 1000}) {
            for (float density : new float[]{1f, 1.5f, 2f, 2.625f, 3f, 4f}) {
                int h = Math.round(hDp * density);
                int tail = Math.round(61f * density) + Math.round(6f * density);
                int end = PlayerPageGeometry.selectorOffset(h, tail);
                check("mode row at viewport top", h - tail - end == 0);
                check("entire selector including footer fits below row", tail + end == h);
                check("selected endpoint persists", PlayerPageGeometry.layoutOffset(0, end, true) == end);
                check("Now Playing starts at zero", PlayerPageGeometry.layoutOffset(0, end, false) == 0);
                int mid = end / 3;
                check("free scroll not snapped on layout", PlayerPageGeometry.layoutOffset(mid, end, false) == mid);
                check("negative overscroll clamped", PlayerPageGeometry.clampOffset(-10, end) == 0);
                check("past selector overscroll clamped", PlayerPageGeometry.clampOffset(end + 10, end) == end);
                check("top chrome is now playing", PlayerPageGeometry.screenAt(0, end, 1) == 0);
                check("selector chrome at endpoint", PlayerPageGeometry.screenAt(end, end, 0) == 1);
                int larger = PlayerPageGeometry.selectorOffset(h + Math.round(90 * density), tail);
                check("fullscreen remeasurement keeps shared row aligned", PlayerPageGeometry.layoutOffset(end, larger, true) == larger);
                check("split-window shrink retains only valid free scroll", PlayerPageGeometry.layoutOffset(end, end / 2, false) == end / 2);
            }
        }
        check("zero viewport", PlayerPageGeometry.selectorOffset(0, 67) == 0);
        check("small viewport no negative child size", PlayerPageGeometry.selectorOffset(40, 67) == 0);
        check("zero travel preserves requested logical page", PlayerPageGeometry.screenAt(0, 0, 1) == 1);

        String page = read(args.length > 0 ? args[0] : "java/com/buddyapps/kokerqualizer/ProPlayerPage.java");
        String pager = read(args.length > 1 ? args[1] : "java/com/buddyapps/kokerqualizer/TwoScreenPager.java");
        // Ignore the commented historical implementation at the end of the pager.
        pager = pager.substring(0, pager.indexOf("// 2026-12-15: the snapping version"));
        check("single physical bar created", count(page, "= buildModeBar();") == 1);
        check("single bar is in original lower controls", page.contains("bigBottom.addView(subTabs,"));
        check("no selector-side copy", !page.contains("listMode.addView(subTabs,") && !page.contains("nowPlayingTabs"));
        check("pager uses actual row", page.contains("pager.setSharedModeRow(subTabs);"));
        int from = page.indexOf("private void onModeButton(int i)");
        int to = page.indexOf("private void selectSub(int i)", from);
        String modeAction = page.substring(from, to);
        check("every mode opens selector", modeAction.contains("showSelector();"));
        check("selecting mode anchors page", modeAction.contains("pager.setScreen(1, false);"));
        check("podcasts route retained", modeAction.contains("c.openTab(EqStore.PRO_TAB_PODCASTS)"));
        check("one row selected and accented", count(page, "subTabs.setSelected(id)") == 1
                && count(page, "subTabs.setAccent(accent)") == 1);
        check("both pages measured against shared row", pager.contains("selectorOffset = PlayerPageGeometry.selectorOffset(h, modeRowTailHeight());")
                && pager.contains("MeasureSpec.makeMeasureSpec(selectorOffset, MeasureSpec.EXACTLY)"));
        check("drag and fling stop at exact row offset", pager.contains("PlayerPageGeometry.clampOffset(y, selectorOffset)")
                && pager.contains("scroller.fling(0, getScrollY(), 0, Math.round(-vy), 0, 0, 0, selectorOffset)"));
        check("pinned row survives layout", pager.contains("PlayerPageGeometry.layoutOffset(getScrollY(), selectorOffset, pinSelector)"));
        check("old empty-player instruction not shown", !page.contains("R.string.player_tap_add"));
        System.out.println("Player page geometry/source regression tests passed (" + assertions + " assertions).");
    }

    private static String read(String path) throws Exception {
        return new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
    }

    private static int count(String src, String needle) {
        int n = 0, at = 0;
        while ((at = src.indexOf(needle, at)) != -1) { n++; at += needle.length(); }
        return n;
    }
}
