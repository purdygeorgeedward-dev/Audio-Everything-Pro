package com.buddyapps.kokerqualizer;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class WebDeckSectionTests {
    public static void main(String[] args) {
        for (int columns = 2; columns <= 6; columns++) {
            verify(WebDeckSites.ALL, columns);
            verify(WebDeckSites.search("YouTube"), columns);
            verify(WebDeckSites.search("no-such-site.example"), columns);
        }
        System.out.println("Web deck sections: 15 grouping, layout and search cases passed.");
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

