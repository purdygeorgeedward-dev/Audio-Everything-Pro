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
        // Real measured widths after insets: portrait and explicit fullscreen never split.
        for (float density : new float[]{1f, 1.5f, 2f, 2.625f, 3f, 3.1875f, 3.5f, 4f}) {
            for (int wDp : new int[]{320, 393, 480, 599, 600, 640, 734, 960, 1280, 1920}) {
                int w = Math.round(wDp * density), gap = Math.round(6f * density);
                check("portrait stays single column", !PlayerPageGeometry.useLandscapePanes(false, false, w, density));
                check("explicit fullscreen takes whole width", !PlayerPageGeometry.useLandscapePanes(true, true, w, density));
                boolean split = PlayerPageGeometry.useLandscapePanes(true, false, w, density);
                check("only wide landscape splits", split == (wDp >= 600));
                if (!split) continue;
                int left = PlayerPageGeometry.landscapeDisplayWidth(w, gap), right = w - left;
                int formerLeft = Math.round((w - gap) * .37f), formerRight = w - gap - formerLeft;
                check("adjacent panes fill measured width", left + right == w);
                check("left display gains reclaimed gutter plus six percentage points", left == Math.round((w-gap)*.43f)+gap && left > formerLeft + gap);
                check("right deck shrinks by the same amount", formerRight - right == left - formerLeft - gap && right < formerRight);
                check("display pane has useful width", left >= Math.round(200f * density));
                check("six source touch cells have ample width", (right - Math.round(34f * density)) / 6 >= Math.round(48f * density));
                check("five transport faces retain ample width", (right - Math.round(34f * density)) / 5 >= Math.round(48f * density));
                check("volume slider retains useful travel after fixed controls", right - Math.round(24f * density) - Math.round(166f * density) >= Math.round(120f * density));
                int margin = 2 * Math.round(10f * density);
                int brand = PlayerPageGeometry.landscapeHeaderWidth(w, margin);
                int nav = w - margin - brand;
                check("top brand and wider navigation fit", brand + nav + margin == w && nav > brand);
                check("top tabs have useful width", nav / 4 >= Math.round(48f * density));
                for (int hDp : new int[]{90, 156, 220, 296, 339, 480, 720}) {
                    int h = Math.round(hDp * density);
                    int min = Math.round(213f * density);
                    int now = PlayerPageGeometry.playerHeight(h, min);
                    int tail = Math.round(68f * density);
                    int endpoint = PlayerPageGeometry.selectorOffset(now, tail);
                    check("right controls remain reachable in short viewports", now >= min && now >= h);
                    check("right mode row scrolls to top", now - tail - endpoint == 0);
                    check("right selector fills remaining viewport", now + PlayerPageGeometry.selectorOffset(h, tail) - endpoint == h);
                    check("rotation preserves pinned selector", PlayerPageGeometry.layoutOffset(0, endpoint, true) == endpoint);
                }
            }
        }
        // Regression: compact landscape deck is content height, not a viewport-sized stretch.
        for (float density : new float[]{1f, 1.5f, 2f, 2.625f, 3.1875f, 4f}) {
            for (float fontScale : new float[]{0.85f, 1f, 1.15f, 1.3f, 1.6f, 2f}) {
                int transport = PlayerPageGeometry.stackedFaceHeight(density, 30f,
                        14f * density * fontScale, 8f, 48f);
                int modes = PlayerPageGeometry.stackedFaceHeight(density, 26f,
                        18f * density * fontScale, 12f, 48f);
                check("transport contains icon and caption", transport >= (30f + 8f) * density + 14f * density * fontScale);
                check("source face contains icon and caption", modes >= (26f + 12f) * density + 18f * density * fontScale);
                check("normal transport not taller than 60dp", fontScale > 1.15f || transport <= Math.ceil(60f * density));
                check("normal source face not taller than 62dp", fontScale > 1.15f || modes <= Math.ceil(62f * density));
                int tail = modes + Math.round(16f * density);
                int natural = transport + tail + Math.round((43f + 40f + 1f) * density);
                for (int hDp : new int[]{90,156,180,220,260,296,339,480,720}) {
                    int h = Math.round(hDp * density);
                    int deck = PlayerPageGeometry.compactPlayerHeight(natural);
                    int sourceAnchor = PlayerPageGeometry.selectorOffset(deck, tail);
                    int max = PlayerPageGeometry.maxScroll(deck, tail, true);
                    int picker = PlayerPageGeometry.pickerHeight(h, tail, true);
                    check("compact landscape deck never stretches", deck == natural);
                    check("same controls even in tall viewport", PlayerPageGeometry.compactPlayerHeight(natural) == deck);
                    check("manual selector endpoint anchors row", deck - tail - sourceAnchor == 0);
                    check("swipe can scroll entire source row offscreen", max == deck && max - sourceAnchor == tail);
                    check("picker fills viewport at maximum scroll", deck + picker - max == h);
                    check("noncompact keeps original anchor", PlayerPageGeometry.maxScroll(deck, tail, false) == sourceAnchor);
                    check("noncompact picker keeps original row visible", PlayerPageGeometry.pickerHeight(h, tail, false) == Math.max(0,h-tail));
                    check("clamped full selector offset", PlayerPageGeometry.clampOffset(max + 100, max) == max);
                    check("true fullscreen has no retained mode row", PlayerPageGeometry.maxScroll(deck, 0, false) == deck);
                    check("rotation can repin full selector without stale pixel offset", PlayerPageGeometry.layoutOffset(0, max, true) == max);
                }
            }
        }
        // The new source-row size is a small, landscape-only increase; the picker still
        // naturally scrolls from the same one shared row, including a complete fullscreen.
        for (float d : new float[]{1f, 1.5f, 2f, 2.625f, 3f, 3.1875f, 4f}) {
            int pad = Math.round(12f*d), six = Math.round(6f*d);
            check("portrait source height unchanged", PlayerPageGeometry.sourceRowExtraHeight(d,false)==0);
            check("landscape source faces only 6dp taller", PlayerPageGeometry.sourceRowExtraHeight(d,true)==six);
            check("portrait source width unchanged", PlayerPageGeometry.sourceRowSideExpansion(d,false,pad)==0);
            int inset = PlayerPageGeometry.sourceRowSideExpansion(d,true,pad);
            check("landscape wider without crossing frame", inset > 0 && pad-inset >= six);
            for (int wDp : new int[]{320, 360, 393, 600, 734, 960, 1280}) {
                int w=Math.round(wDp*d);
                double oldFace=(w-2*pad-10*d)/6d-d, newFace=(w-2*pad+2*inset-10*d)/6d-d;
                check("all six faces wider", newFace > oldFace && newFace-oldFace <= 3*d);
                for (int hDp : new int[]{100,156,220,296,340,480,720}) {
                    int h=Math.round(hDp*d), tail=Math.round(68*d)+six;
                    int natural=Math.round(213*d)+six;
                    int anchor=PlayerPageGeometry.selectorOffset(natural,tail);
                    check("sized row anchored at selector top", natural-tail-anchor==0);
                    check("picker still fills right viewport", natural+PlayerPageGeometry.pickerHeight(h,tail,true)-PlayerPageGeometry.maxScroll(natural,tail,true)==h);
                    check("podcast fullscreen removes source tail", PlayerPageGeometry.pickerHeight(h,0,false)==h);
                    check("podcast full view reclaims complete width", !PlayerPageGeometry.useLandscapePanes(true,true,w,d));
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
        String modeBar = page.substring(page.indexOf("private ProPlayerViews.SubTabBar buildModeBar()"),
                page.indexOf("private void selectModeBar(int id)"));
        String bar = modeBar.replaceAll("\\s+", "");
        check("source labels end in Podcasts then Settings",
                bar.contains("newString[]{s(R.string.player_sub_playlist),s(R.string.player_sub_folders),s(R.string.player_sub_radio),s(R.string.player_sub_web),s(R.string.podcasts_title),s(R.string.player_sub_settings)}"));
        check("mode icons retain corresponding destinations",
                bar.contains("newString[]{\"queue_music\",\"folder\",\"radio\",\"language\",\"headphones\",\"settings\"}"));
        check("tap targets use matching stable IDs in visual order",
                bar.contains("newint[]{PlayerStore.SUB_PLAYLIST,PlayerStore.SUB_FOLDERS,PlayerStore.SUB_RADIO,PlayerStore.SUB_WEB,PlayerStore.SUB_PODCASTS,PlayerStore.SUB_SETTINGS}"));
        check("visual smoke taps the same sequence",
                read("tools/android-visual-smoke.py").contains("MODES = [\"Playlist\", \"Folders\", \"Radio\", \"Web\", \"Podcasts\", \"Settings\"]"));

        check("same artwork column reparented only for wide landscape", page.contains("bigMode.removeView(bigCol);")
                && page.contains("paneHost.addView(bigCol, 0,") && page.contains("paneHost.removeView(bigCol);")
                && page.contains("bigMode.addView(bigCol, 0,"));
        check("pager mounted once independently of left pane", count(page, "paneHost.addView(pager,") == 1
                && count(page, "new TwoScreenPager(ctx)") == 1);
        check("fixed analyzer still active on the selector", page.contains("return splitLandscape || nowPlayingShown;")
                && page.contains("visible && isPlayerDisplayVisible() && !showExternal"));
        check("right deck keeps natural height, no weighted rows", page.contains("pager.setCompactLandscape(split);")
                && !page.contains("setPaneRowWeight(") && !page.contains("panelParams.height = split ?"));
        check("explicit full-screen action anchors selector", page.contains("private void setExpandedFromSelector(boolean open)")
                && page.contains("setExpandedListOpen(open);\n        pager.setScreen(1, false);")
                && page.contains("v -> setExpandedFromSelector(!expandedListOpen)"));
        check("actual available width and fullscreen gate", page.contains("useLandscapePanes(landscape, expandedListOpen, width, d)"));
        check("real margin removed without overlap", page.contains("pagerParams.leftMargin = 0;")
                && page.contains("landscapeDisplayWidth(width, ProTheme.dpi(ctx, 6))"));
        check("zero and undersized widths clamp safely", PlayerPageGeometry.landscapeDisplayWidth(0, 6) == 0
                && PlayerPageGeometry.landscapeDisplayWidth(3, 6) == 3);
        String chrome = read("java/com/buddyapps/kokerqualizer/ProUiController.java");
        String widget = read("java/com/buddyapps/kokerqualizer/ProWidgets.java");
        check("header and tabs share one row in landscape", chrome.contains("setOrientation(next ? HORIZONTAL : VERTICAL)")
                && chrome.contains("topChrome.addView(header,") && chrome.contains("topChrome.addView(tabs, tlp)"));
        check("landscape top tabs remain stacked", widget.contains("boolean stacked = landscapeTabs() || fit < 0.8f;"));
        check("single bar is in original lower controls", page.contains("bigBottom.addView(subTabs,"));
        check("no selector-side copy", !page.contains("listMode.addView(subTabs,") && !page.contains("nowPlayingTabs"));
        check("pager uses actual row", page.contains("pager.setSharedModeRow(subTabs);"));
        int from = page.indexOf("private void onModeButton(int i)");
        int to = page.indexOf("private void selectSub(int i)", from);
        String modeAction = page.substring(from, to);
        check("each source button retains its position", modeAction.contains("pager.preserveCurrentOffset();")
                && modeAction.contains("selectSub(i);") && !modeAction.contains("pager.setScreen("));
        check("podcast and music switches use stationary source route",
                modeAction.contains("c.openPlayerSourceTab(EqStore.PRO_TAB_PODCASTS)")
                && modeAction.contains("c.openPlayerSourceTab(EqStore.PRO_TAB_PLAYER)"));
        check("source tap stops old animation and clears pin without scrolling",
                pager.contains("void preserveCurrentOffset() {\n        scroller.forceFinished(true);\n        programmaticScroll = false;\n        pinSelector = false;\n        pinFullSelector = false;\n    }"));
        check("dedicated podcast navigation no longer forces big view on source tap",
                page.contains("if (!preservePlayerPosition) ps.bigView = true;")
                && page.contains("if (!preservePlayerPosition) applyMode();"));
        check("top-level Player navigation still resets but source selection does not",
                chrome.contains("selectTab(index, true);")
                && chrome.contains("showTab(index, preservePlayerPosition);")
                && chrome.contains("if (!preservePlayerPosition && index == EqStore.PRO_TAB_PLAYER")
                && chrome.contains("showPodcastDestination(podcasts, preservePlayerPosition)"));
        for (int viewport : new int[]{120, 200, 320, 600, 800}) {
            for (int current : new int[]{0, 1, viewport/2, viewport-1, viewport}) {
                check("normal source resets do not move scroll offset",
                        PlayerPageGeometry.layoutOffset(current, viewport, false) == current);
                check("source changes clamp only when new content is smaller",
                        PlayerPageGeometry.layoutOffset(current, viewport/2, false) == Math.min(current,viewport/2));
            }
        }
        check("one row selected and accented", count(page, "subTabs.setSelected(id)") == 1
                && count(page, "subTabs.setAccent(accent)") == 1);
        check("natural full control height measured before constrained landscape layout",
                pager.contains("now.measure(cw, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))")
                && pager.contains("nowHeight = PlayerPageGeometry.playerHeight(h, now.getMeasuredHeight())"));
        check("selector travel uses actual player height; selector fills viewport below the same row",
                pager.contains("selectorOffset = PlayerPageGeometry.selectorOffset(nowHeight, tail);")
                && pager.contains("int selectorHeight = PlayerPageGeometry.pickerHeight(h, tail, compactLandscape);")
                && pager.contains("MeasureSpec.makeMeasureSpec(selectorHeight, MeasureSpec.EXACTLY)"));
        check("drag and fling use complete free-scroll extent", pager.contains("PlayerPageGeometry.clampOffset(y, maxOffset)")
                && pager.contains("scroller.fling(0, getScrollY(), 0, Math.round(-vy), 0, 0, 0, maxOffset)"));
        check("pinned row or fully scrolled list survives remeasure", pager.contains("pinSelector ? pinnedOffset()")
                && pager.contains("return pinFullSelector ? maxOffset : selectorOffset;"));
        check("upward swipes first reveal whole picker in split", pager.contains("(!compactLandscape || dir < 0)")
                && pager.contains("if (dir > 0 && getScrollY() >= maxOffset) return false;"));
        check("old empty-player instruction not shown", !page.contains("R.string.player_tap_add"));
        check("full-screen lists hide the shared mode row", page.contains("subTabs.setVisibility(listFullscreen ? View.GONE : View.VISIBLE)"));
        check("oversized full-screen control is gone", page.contains("expandedListToggle.setVisibility(View.GONE)"));
        check("folders full screen and Done share bottom toolbar", page.contains("tool(expandedListOpen ? \"double_arrow_down\" : \"double_arrow_up\""));
        check("all three list footers get inline labels", page.contains("b.setInlineLabel(true)"));
        check("folders alone get compact headings", page.contains("header.setCompactFolder(ps.subTab == PlayerStore.SUB_FOLDERS)"));
        check("compact list footer clears frame and table without a blank row", page.contains("expandedListOpen || compactListFooter ? 4 : 6") && page.contains("footer.topMargin = ProTheme.dpi(ctx, compactListFooter ? 2 : 6)"));
        String views = read("java/com/buddyapps/kokerqualizer/ProPlayerViews.java");
        check("transport and source rows stack identically in both orientations",
                !views.contains("transportLabel && landscape(getContext())")
                && !views.contains("boolean inline = landscape(getContext());")
                && views.contains("stackedFaceHeight(d, TRANSPORT_ICON_SLOT_DP,")
                && views.contains("stackedFaceHeight(d, BUTTON_ICON_DP,")
                && !views.contains("land ? 35f : 30f"));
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
        check("slightly larger source faces wired only to source row", views.contains("sourceRowExtraHeight(d, landscape(getContext()))")
                && page.contains("sourceParams.leftMargin = sourceParams.rightMargin = -sourceInset;"));
        check("podcast fullscreen control stays in the measured toolbar", podcasts.contains("fullScreenButton = button(toolbar,")
                && podcasts.contains("v -> toggleFullScreen.run()"));
        check("podcast Full Screen and Done use existing glyphs", podcasts.contains("R.string.player_playlist_done : R.string.player_expand_list")
                && podcasts.contains("expanded ? \"double_arrow_down\" : \"double_arrow_up\""));
        check("podcast expanded state shares real selector gate", page.contains("podcasts.setFullScreen(open && ps.subTab == PlayerStore.SUB_PODCASTS)")
                && page.contains("(table || sub == PlayerStore.SUB_PODCASTS) && expandedListOpen"));
        check("podcast fullscreen hides top chrome", chrome.contains("currentTab() == EqStore.PRO_TAB_PLAYER || currentTab() == EqStore.PRO_TAB_PODCASTS)\n                && playerPage.isExpandedListOpen()"));
        check("podcast Back exits expanded state first", page.indexOf("if (expandedListOpen) {",page.indexOf("boolean closePodcastPage()")) < page.indexOf("podcasts.navigateBack()",page.indexOf("boolean closePodcastPage()")));
        check("podcast collections have no duplicate heading row", podcasts.contains("headingRow.setVisibility(collection ? View.GONE : View.VISIBLE)"));
        check("podcast pinch stays operational", podcasts.contains("setGridColumns(columns() - 1)") && podcasts.contains("setGridColumns(columns() + 1)"));
        check("podcast plus and minus not displayed", !podcasts.contains("gridSize.setVisibility(show ?"));
        check("podcast search halo gets clearance", podcasts.contains("searchFieldParams.rightMargin = ProTheme.dpi(ctx, MetalPanelDrawable.HALO_DP)"));
        check("settings destination has no duplicated heading", !page.contains("new ProWidgets.SectionTitle(ctx, up(R.string.player_sub_settings)"));
        String web = read("java/com/buddyapps/kokerqualizer/ProWebDeck.java");
        check("web shares parent frame rather than nesting another frame",
                web.contains("view = new LinearLayout(activity);") && !web.contains("view = ProPages.column(activity)")
                && !web.contains("ProPages.tintFrame(view,"));
        check("existing dark content panel and width-derived tile sizing retained",
                web.contains("panel.setBackground(blackPanel);") && web.contains("Math.round(inner * 0.9f)"));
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
