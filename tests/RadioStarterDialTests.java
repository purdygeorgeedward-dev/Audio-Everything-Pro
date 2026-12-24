package com.buddyapps.kokerqualizer;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class RadioStarterDialTests {
    public static void main(String[] args) {
        List<PlayerQueue.Track> rows = RadioStarterDial.stations();
        if (rows.size() != 9) throw new AssertionError("Expected nine curated stations");
        Set<String> titles = new HashSet<>(), urls = new HashSet<>();
        for (PlayerQueue.Track t : rows) {
            if (!t.radio || !t.uri.startsWith("https://") || !titles.add(t.title)
                    || !urls.add(t.uri) || t.genre.isEmpty() || t.location.isEmpty())
                throw new AssertionError("Invalid starter station " + t.title);
        }
        for (String name : new String[]{"BBC World Service", "FIP", "Radio Paradise",
                "SomaFM Indie Pop Rocks!", "KERA 90.1", "KXT 91.7"})
            if (!titles.contains(name)) throw new AssertionError("Missing " + name);
        PlayerQueue.Track kroq = rows.get(0);
        if (!kroq.favicon.startsWith("https://images.castfire.com/"))
            throw new AssertionError("KROQ needs its published artwork");
        String logo = kroq.favicon;
        PlayerQueue.Track saved = kroq.copy();
        saved.favicon = "";
        if (!logo.equals(RadioStarterDial.publishedLogo(saved)))
            throw new AssertionError("Previously saved KROQ must recover artwork");
        saved.uri = "https://live.amperwave.net/manifest/audacy-kroqfmaac-imc?source=radio";
        if (!logo.equals(RadioStarterDial.publishedLogo(saved)))
            throw new AssertionError("KROQ manifest stream must recover artwork");
        saved.uri = "https://live.amperwave.net/direct/audacy-kroqhd2aac-imc";
        if (!RadioStarterDial.publishedLogo(saved).isEmpty())
            throw new AssertionError("Do not reuse the main KROQ logo for other streams");
        saved.uri = "https://example.org/direct/audacy-kroqfmaac-imc";
        if (!RadioStarterDial.publishedLogo(saved).isEmpty())
            throw new AssertionError("Do not match unrelated stream hosts");
        for (int i = 1; i < rows.size(); i++)
            if (!rows.get(i).favicon.isEmpty())
                throw new AssertionError("Unrelated station artwork changed");
        rows.get(0).title = "Edited Favorite";
        if (RadioStarterDial.stations().get(0).title.equals("Edited Favorite"))
            throw new AssertionError("Preset state leaked into a fresh starter list");
        // Radio browsing and prefetch use the exact same ordered, de-duplicated default list.
        List<PlayerQueue.Track> starter = RadioStarterDial.stations();
        PlayerQueue.Track duplicateStarter = starter.get(0).copy();
        PlayerQueue.Track popular = starter.get(1).copy();
        popular.uri = "https://example.org/popular";
        popular.title = "Popular";
        List<PlayerQueue.Track> merged = RadioStarterDial.withPopular(starter,
                java.util.Arrays.asList(duplicateStarter, popular, popular.copy()));
        if (merged.size() != 10 || merged.get(9) != popular || merged.get(0) != starter.get(0))
            throw new AssertionError("Default prefetch must match starter-first browse order without duplicates");
        if (RadioStarterDial.withPopular(starter, java.util.Collections.emptyList()).size() != 9)
            throw new AssertionError("Offline default still includes the starter stations");
        if (starter.size() != 9)
            throw new AssertionError("Merge must not change the fixed starter list");
        System.out.println("Radio starter dial tests passed");
    }
}
