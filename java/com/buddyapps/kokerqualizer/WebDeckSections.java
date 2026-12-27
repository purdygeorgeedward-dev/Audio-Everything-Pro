package com.buddyapps.kokerqualizer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;

/** Groups the existing catalog into full-width headings and equal-column tile rows. */
final class WebDeckSections {
    static final class Row {
        final WebDeckSites.Category category;
        final List<WebDeckSites.Site> sites;
        Row(WebDeckSites.Category category, List<WebDeckSites.Site> sites) {
            this.category = category;
            this.sites = Collections.unmodifiableList(new ArrayList<>(sites));
        }
        boolean isHeading() { return sites.isEmpty(); }
    }

    static int defaultColumns(boolean landscape) { return landscape ? 8 : 4; }

    // Keep the existing portrait pinch range; landscape must be able to return to eight.
    static int pinchColumns(int current, boolean landscape, boolean spread) {
        int max = landscape ? 8 : 6;
        return Math.max(2, Math.min(max, current + (spread ? -1 : 1)));
    }

    static List<Row> rows(List<WebDeckSites.Site> input, int columns) {
        if (columns < 1) throw new IllegalArgumentException("columns");
        EnumMap<WebDeckSites.Category, List<WebDeckSites.Site>> grouped =
                new EnumMap<>(WebDeckSites.Category.class);
        for (WebDeckSites.Site site : input) {
            grouped.computeIfAbsent(site.category, ignored -> new ArrayList<>()).add(site);
        }
        List<Row> result = new ArrayList<>();
        // Music leads the visible deck, without changing enum ordinals or other category order.
        List<WebDeckSites.Category> displayOrder = new ArrayList<>();
        Collections.addAll(displayOrder, WebDeckSites.Category.values());
        displayOrder.remove(WebDeckSites.Category.MUSIC);
        displayOrder.add(0, WebDeckSites.Category.MUSIC);
        for (WebDeckSites.Category category : displayOrder) {
            List<WebDeckSites.Site> group = grouped.get(category);
            if (group == null || group.isEmpty()) continue;
            result.add(new Row(category, Collections.emptyList()));
            for (int i = 0; i < group.size(); i += columns) {
                result.add(new Row(category, group.subList(i, Math.min(i + columns, group.size()))));
            }
        }
        return Collections.unmodifiableList(result);
    }

    private WebDeckSections() {}
}

