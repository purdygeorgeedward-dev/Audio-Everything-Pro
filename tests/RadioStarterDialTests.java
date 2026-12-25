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
        String[] expected = {
                "images.castfire.com/", "somafm.com/logos/400/indiepop400.png",
                "www.kexp.org/static/assets/img/KEXP_ios_safari_152px.png",
                "kera-org-media-library.s3.us-west-2.amazonaws.com/",
                "kxt.org/wp-content/themes/kxt-joints/assets/images/apple-icon-touch.png",
                "ichef.bbci.co.uk/images/ic/raw/p0kps3vt.png.webp",
                "thumb.wikimedia.org/wikipedia/commons/thumb/1/16/FIP_logo_2021.svg/",
                "radioparadise.com/apple-touch-icon.png", "www.jazz24.org/apple-touch-icon.png"
        };
        Set<String> logos = new HashSet<>();
        for (int i = 0; i < rows.size(); i++) {
            PlayerQueue.Track t = rows.get(i);
            if (!t.favicon.startsWith("https://" + expected[i]) || !logos.add(t.favicon))
                throw new AssertionError("Missing or wrong published artwork for " + t.title);
            PlayerQueue.Track oldFavorite = t.copy();
            oldFavorite.favicon = "https://example.org/stale-wrong-icon.png";
            if (!t.favicon.equals(RadioStarterDial.publishedLogo(oldFavorite)))
                throw new AssertionError("Old Favorite retains stale artwork for " + t.title);
        }
        saved.uri = "https://ice5.somafm.com/indiepop-128-aac";
        if (!rows.get(1).favicon.equals(RadioStarterDial.publishedLogo(saved)))
            throw new AssertionError("SomaFM alternate Indie Pop stream must recover its own logo");
        for (String unrelated : new String[]{
                "https://ice5.somafm.com/groovesalad-128-mp3",
                "https://ice5.somafm.com/indiepop2-128-mp3",
                "https://ice5.somafm.com.example.org/indiepop-128-mp3",
                "https://kera-ice.streamguys1.com/keraother",
                "https://icecast.radiofrance.fr/fiprock-midfi.mp3",
                "https://stream.live.vc.bbcmedia.co.uk/bbc_radio_fourfm",
                "https://knkx-live-a.edge.audiocdn.com/other_256k",
                "file:///indiepop-128-mp3", "not a URL"}) {
            saved.uri = unrelated;
            if (!RadioStarterDial.publishedLogo(saved).isEmpty())
                throw new AssertionError("Unrelated channel got a starter station's logo " + unrelated);
        }
        saved.uri = rows.get(3).uri;
        saved.radio = false;
        if (!RadioStarterDial.publishedLogo(saved).isEmpty())
            throw new AssertionError("Do not match non-radio tracks");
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
