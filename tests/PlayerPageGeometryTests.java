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
                int folderFull = PlayerPageGeometry.selectorOffset(h, 0);
                check("folders full screen occupies whole viewport without shared row", folderFull == h);
                check("folders full screen remains pinned", PlayerPageGeometry.layoutOffset(end, folderFull, true) == h);
                check("split-window shrink retains only valid free scroll", PlayerPageGeometry.layoutOffset(end, end / 2, false) == end / 2);
            }
        }
        // Rendered mode faces collapsed in the owner's landscape screenshots after the
        // 132-dp header left only about 156 dp; natural controls exceed that viewport.
        for (int hDp : new int[]{80, 120, 138, 156, 180, 220, 296, 360, 600}) {
            for (int naturalDp : new int[]{180, 220, 280, 340}) {
                for (float density : new float[]{1f, 1.5f, 2.625f, 3.1875f, 4f}) {
                    int h = Math.round(hDp * density), n = Math.round(naturalDp * density), tail = Math.round(67 * density);
                    int player = PlayerPageGeometry.playerHeight(h, n);
                    int offset = PlayerPageGeometry.selectorOffset(player, tail), selector = PlayerPageGeometry.selectorOffset(h, tail);
                    check("all player controls have natural space", player >= n && player >= h);
                    check("original mode row anchored at top on selector", player - tail - offset == 0);
                    check("selector fills only available viewport", tail + selector == h);
                    check("no additional blank content under selector", player + selector - offset == h);
                    check("full screen hides row and takes whole viewport", PlayerPageGeometry.selectorOffset(h, 0) == h);
                    check("ample portrait retains original one-viewport player", h < n || player == h);
                }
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
        check("natural full control height measured before constrained landscape layout",
                pager.contains("now.measure(cw, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))")
                && pager.contains("nowHeight = PlayerPageGeometry.playerHeight(h, now.getMeasuredHeight())"));
        check("selector travel uses actual player height; selector fills viewport below the same row",
                pager.contains("selectorOffset = PlayerPageGeometry.selectorOffset(nowHeight, tail);")
                && pager.contains("int selectorHeight = PlayerPageGeometry.selectorOffset(h, tail);")
                && pager.contains("MeasureSpec.makeMeasureSpec(selectorHeight, MeasureSpec.EXACTLY)"));
        check("drag and fling stop at exact row offset", pager.contains("PlayerPageGeometry.clampOffset(y, selectorOffset)")
                && pager.contains("scroller.fling(0, getScrollY(), 0, Math.round(-vy), 0, 0, 0, selectorOffset)"));
        check("pinned row survives layout", pager.contains("PlayerPageGeometry.layoutOffset(getScrollY(), selectorOffset, pinSelector)"));
        check("old empty-player instruction not shown", !page.contains("R.string.player_tap_add"));
        check("full-screen lists hide the shared mode row", page.contains("subTabs.setVisibility(listFullscreen ? View.GONE : View.VISIBLE)"));
        check("oversized full-screen control is gone", page.contains("expandedListToggle.setVisibility(View.GONE)"));
        check("folders full screen and Done share bottom toolbar", page.contains("tool(expandedListOpen ? \"double_arrow_down\" : \"double_arrow_up\""));
        check("all three list footers get inline labels", page.contains("b.setInlineLabel(true)"));
        check("folders alone get compact headings", page.contains("header.setCompactFolder(ps.subTab == PlayerStore.SUB_FOLDERS)"));
        check("compact list footer clears frame and table without a blank row", page.contains("expandedListOpen || compactListFooter ? 4 : 6") && page.contains("footer.topMargin = ProTheme.dpi(ctx, compactListFooter ? 2 : 6)"));
        String views = read("java/com/buddyapps/kokerqualizer/ProPlayerViews.java");
        String podcasts = read("java/com/buddyapps/kokerqualizer/PodcastsPage.java");
        String actionRow = read("java/com/buddyapps/kokerqualizer/MeasuredActionRow.java");
        check("orientation-specific layout wired to measured row", actionRow.contains("Configuration.ORIENTATION_LANDSCAPE")
                && actionRow.contains("ActionRowWidths.useInline(toolRow, portrait, widths, available)")
                && actionRow.contains("child).useRowInline(inline)"));
        check("footer measures height using orientation decision", views.contains("ActionRowWidths.toolHeightDp(inlineLabel, rowInline, compact)"));
        check("changed orientation invalidates the child measurement", views.contains("rowInline = inline;\n            // Orientation can change") && views.contains("forceLayout();"));
        check("stacked icon no longer shrunk to 16dp", !views.contains("if (inlineLabel && !rowInline) is = 16 * d;"));
        check("folder header about half height", views.contains("compactFolder ? 20 * scale"));
        check("podcast category buttons share one measured toolbar", podcasts.contains("LinearLayout toolbar = new MeasuredActionRow(ctx)")
                && podcasts.contains("discoverButton = button(toolbar,")
                && podcasts.contains("showsButton = button(toolbar,")
                && podcasts.contains("options = button(toolbar,")
                && podcasts.contains("featuredButton = button(toolbar,")
                && podcasts.contains("topButton = button(toolbar,")
                && !podcasts.contains("root.addView(discoveryTabs,"));
        check("podcast collections have no duplicate heading row", podcasts.contains("headingRow.setVisibility(collection ? View.GONE : View.VISIBLE)"));
        check("podcast pinch stays operational", podcasts.contains("setGridColumns(columns() - 1)") && podcasts.contains("setGridColumns(columns() + 1)"));
        check("podcast plus and minus not displayed", !podcasts.contains("gridSize.setVisibility(show ?"));
        check("podcast search halo gets clearance", podcasts.contains("searchFieldParams.rightMargin = ProTheme.dpi(ctx, MetalPanelDrawable.HALO_DP)"));
        check("settings destination has no duplicated heading", !page.contains("new ProWidgets.SectionTitle(ctx, up(R.string.player_sub_settings)"));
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
