package com.buddyapps.kokerqualizer;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class WebDeckSectionTests {
    public static void main(String[] args) {
        verifyOrientation();
        for (int columns = 2; columns <= 8; columns++) {
            verify(WebDeckSites.ALL, columns);
            verifyMusicFirst(columns);
            verify(WebDeckSites.search("YouTube"), columns);
            verify(WebDeckSites.search("no-such-site.example"), columns);
        }
        System.out.println("Web deck sections: 28 grouping/layout/search/order cases and 26 orientation/pinch checks passed.");
    }
    private static void verifyOrientation() {
        require(WebDeckSections.defaultColumns(false) == 4, "portrait has four columns");
        require(WebDeckSections.defaultColumns(true) == 8, "landscape has eight columns");
        for (boolean landscape : new boolean[]{false, true}) {
            int max = landscape ? 8 : 6;
            for (int current = 2; current <= max; current++) {
                require(WebDeckSections.pinchColumns(current, landscape, true) == Math.max(2, current - 1), "spread");
                require(WebDeckSections.pinchColumns(current, landscape, false) == Math.min(max, current + 1), "pinch");
            }
        }
    }
    private static void verifyMusicFirst(int columns) {
        List<WebDeckSections.Row> rows = WebDeckSections.rows(WebDeckSites.ALL, columns);
        require(rows.get(0).isHeading() && rows.get(0).category == WebDeckSites.Category.MUSIC,
                "Music must be the first visible heading");
        require(rows.get(1).category == WebDeckSites.Category.MUSIC
                && rows.get(1).sites.get(0).name.equals("Suno")
                && rows.get(1).sites.get(1).name.equals("Udio"),
                "Suno and Udio must be adjacent in the first Music row");
        WebDeckSites.Category[] expected = {WebDeckSites.Category.MUSIC, WebDeckSites.Category.NEWS,
                WebDeckSites.Category.FILM_TV, WebDeckSites.Category.VIDEO, WebDeckSites.Category.SPORTS,
                WebDeckSites.Category.FREE_LIBRARY, WebDeckSites.Category.INTERNATIONAL, WebDeckSites.Category.AUDIOBOOKS};
        int heading = 0;
        for (WebDeckSections.Row row : rows) if (row.isHeading())
            require(heading < expected.length && row.category == expected[heading++],
                    "remaining category order must be preserved");
        require(heading == expected.length, "all category headings present");
    }
    private static void verify(List<WebDeckSites.Site> input, int columns) {
        Set<WebDeckSites.Site> actual = new HashSet<>();
        Set<WebDeckSites.Category> headings = new HashSet<>();
        WebDeckSites.Category current = null;
        for (WebDeckSections.Row row : WebDeckSections.rows(input, columns)) {
            if (row.isHeading()) {
                require(headings.add(row.category), "duplicate heading");
                current = row.category;
            } else {
                require(row.category == current, "row must follow its own heading");
                require(row.sites.size() <= columns, "row overflows");
                for (WebDeckSites.Site site : row.sites) {
                    require(site.category == current, "cross-category row");
                    require(actual.add(site), "duplicate site");
                }
            }
        }
        require(actual.size() == input.size() && actual.containsAll(input), "all matches preserved");
        for (WebDeckSites.Category c : headings)
            require(input.stream().anyMatch(site -> site.category == c), "empty category heading");
    }
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}

