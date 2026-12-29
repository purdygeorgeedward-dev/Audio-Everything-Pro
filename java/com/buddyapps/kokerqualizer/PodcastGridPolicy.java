package com.buddyapps.kokerqualizer;

/** Podcast grid sizing profiles, preserving legacy portrait preferences. */
final class PodcastGridPolicy {
    static final int MIN = 2, MAX = 6;
    private PodcastGridPolicy() {}

    static String key(boolean episode, boolean landscape, boolean expanded) {
        String base = episode ? "podcastEpisodeGridColumns" : "podcastGridColumns";
        if (!landscape) return base;
        return base + (expanded ? "_landscape_full" : "_landscape_split");
    }

    static int defaultColumns(boolean landscape, boolean expanded) {
        return landscape && expanded ? 6 : 3;
    }

    static int clamp(int columns) { return Math.max(MIN, Math.min(MAX, columns)); }
}
