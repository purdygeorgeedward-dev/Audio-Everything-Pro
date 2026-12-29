package com.buddyapps.kokerqualizer;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/** Source-bound checks of the actual outer FRAME clearance and scrolling viewport contract. */
public final class SelectorFrameGeometryTests {
    static int assertions;
    static void check(boolean b, String description) {
        if (!b) throw new AssertionError(description);
        assertions++;
    }
    static String read(String name) throws Exception {
        return new String(Files.readAllBytes(Paths.get("java/com/buddyapps/kokerqualizer/" + name + ".java")),
                StandardCharsets.UTF_8);
    }
    public static void main(String[] args) throws Exception {
        String page = read("ProPlayerPage");
        String pages = read("ProPages");
        String metal = read("MetalPanelDrawable");
        String deck = read("ProWebDeck");
        String widgets = read("ProWidgets");
        String pager = read("TwoScreenPager");
        check(pages.contains("EqStore.DEFAULT_UI_ACCENT, 2)"), "FRAME inset is 2dp");
        check(metal.contains("stroke.setStrokeWidth(dpUnit * 1.2f)"), "outer stroke is 1.2dp");
        check(page.contains("open ? 4 : 12"), "expanded lists clear side border");
        check(page.contains("listFullscreen ? 4 : 6"), "expanded lists clear top border");
        check(page.contains("expandedListOpen || compactListFooter ? 4 : 6"), "compact footer clears bottom border");
        check(page.contains("footer.topMargin = ProTheme.dpi(ctx, compactListFooter ? 2 : 6);"), "table and footer separate");
        check(deck.contains("view = new LinearLayout(activity);") && !deck.contains("view = ProPages.column(activity);"), "web search uses shared Player frame without nested border");
        check(widgets.contains("if (g instanceof TwoScreenPager || g instanceof android.widget.AbsListView"), "halo helper stops at pager");
        check(pager.contains("canvas.clipRect(getScrollX(), getScrollY(), getScrollX() + getWidth(), getScrollY() + getHeight());"),
                "pager clips within scrolled viewport, including halo/outside children");
        // Screen profiles include the A26 density, both orientations and short split-window surfaces.
        for (float d : new float[]{1f, 1.5f, 2f, 2.625f, 3f, 3.1875f, 3.5f, 4f}) {
            for (int wDp : new int[]{320, 339, 393, 480, 640, 734, 960}) {
                for (int hDp : new int[]{156, 180, 220, 339, 480, 734}) {
                    for (boolean expanded : new boolean[]{false, true}) {
                        int w = Math.round(wDp * d), h = Math.round(hDp * d);
                        int side = Math.round((expanded ? 4 : 12) * d);
                        int bottom = Math.round(4 * d), gap = Math.round(2 * d);
                        double frameInnerEdge = 2.6 * d;
                        check(side >= frameInnerEdge && bottom >= frameInnerEdge, "footer does not cross frame face");
                        check(w > 2 * side && h > bottom + gap + Math.round((hDp >= wDp ? 56 : 44) * d), "nonzero list space");
                        int tail = expanded ? 0 : Math.round(67 * d);
                        int natural = Math.round(280 * d);
                        int now = PlayerPageGeometry.playerHeight(h, natural);
                        int offset = PlayerPageGeometry.selectorOffset(now, tail);
                        int selector = PlayerPageGeometry.selectorOffset(h, tail);
                        check(now - offset == tail && now + selector - offset == h, "shared row and selector span viewport");
                    }
                }
            }
        }
        System.out.println(assertions + " selector frame geometry assertions passed");
    }
}
