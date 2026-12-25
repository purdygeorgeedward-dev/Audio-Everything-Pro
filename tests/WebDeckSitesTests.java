package com.buddyapps.kokerqualizer;

import java.net.URI;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class WebDeckSitesTests {
    public static void main(String[] args) {
        require(WebDeckSites.ALL.size() == 134, "eligible shortcuts are retained");
        Set<String> names = new HashSet<>();
        Set<String> urls = new HashSet<>();
        Set<String> iconKeys = new HashSet<>();
        for (WebDeckSites.Site site : WebDeckSites.ALL) {
            URI url = URI.create(site.url);
            require("https".equals(url.getScheme()) && url.getHost() != null
                    && url.getUserInfo() == null && url.getFragment() == null,
                    "valid HTTPS destination for " + site.name);
            require(names.add(site.name.toLowerCase(Locale.ROOT)), "unique label " + site.name);
            require(urls.add(site.url), "unique URL " + site.url);
            require(iconKeys.add(WebDeckSites.iconKey(site.name)), "unique bundled icon key for " + site.name);
        }
        for (String name : new String[]{"NPR", "SomaFM", "KROQ",
                "WFMU", "Pocket Casts", "Apple Podcasts", "Radiolab", "This American Life", "Podbean"}) {
            require(WebDeckSites.search(name).isEmpty(), "excluded from Web: " + name);
        }
        require(WebDeckSites.ALL.get(0).name.equals("YouTube") && WebDeckSites.ALL.get(1).name.equals("Suno"),
                "keep the approved first tiles");
        require(WebDeckSites.search("  ").size() == 134, "clear search shows the entire catalog");
        require(WebDeckSites.search("yOuTuBe").size() == 3, "find YouTube variants");
        require(WebDeckSites.search("tubitv.com").get(0).name.equals("Tubi"), "search by host");
        require(WebDeckSites.search("Suno").get(0).url.equals("https://suno.com/explore"), "Suno Explore");
        require(WebDeckSites.search("Civitai", WebDeckSites.Category.VIDEO).size() == 1
                && WebDeckSites.search("civitai.com").get(0).url.equals("https://civitai.com/"), "official Civitai shortcut");
        require(WebDeckSites.search("not-a-media-site.example").isEmpty(), "no match does not show other links");
        for (WebDeckSites.Category category : WebDeckSites.Category.values()) {
            require(!WebDeckSites.search("", category).isEmpty(), "nonempty category " + category);
        }
        require(WebDeckSites.search("", WebDeckSites.Category.NEWS).size() == 7, "seven news shortcuts");
        require(WebDeckSites.search("Al Jazeera English", WebDeckSites.Category.NEWS).get(0).url.equals("https://www.aljazeera.com/video/live/"),
                "Al Jazeera English opens the publisher live page");
        require(WebDeckSites.iconKey("Al Jazeera English").equals("al_jazeera_english"), "Al Jazeera English matches its bundled PNG");
        require(WebDeckSites.search("ABC News Live", WebDeckSites.Category.NEWS).get(0).url.equals("https://abcnews.com/Live"),
                "ABC News Live opens the publisher live page");
        require(WebDeckSites.iconKey("ABC News Live").equals("abc_news_live"), "ABC News Live matches its bundled PNG");
        require(WebDeckSites.search("CBS News 24/7", WebDeckSites.Category.NEWS).get(0).url.equals("https://www.cbsnews.com/live/"),
                "CBS News 24/7 opens the publisher live page");
        require(WebDeckSites.iconKey("CBS News 24/7").equals("cbs_news_24_7"), "CBS News 24/7 matches its bundled PNG");
        require(WebDeckSites.search("NBC News NOW", WebDeckSites.Category.NEWS).get(0).url.equals("https://www.nbcnews.com/now"),
                "NBC News NOW opens the publisher live page");
        require(WebDeckSites.iconKey("NBC News NOW").equals("nbc_news_now"), "NBC News NOW matches its bundled PNG");
        require(WebDeckSites.search("Sky News", WebDeckSites.Category.NEWS).get(0).url.equals("https://news.sky.com/watch-live"),
                "Sky News opens the publisher live page");
        require(WebDeckSites.iconKey("Sky News").equals("sky_news"), "Sky News matches its bundled PNG");
        require(WebDeckSites.search("CNN", WebDeckSites.Category.NEWS).get(0).url.equals("https://www.cnn.com/videos"),
                "CNN video destination");
        require(WebDeckSites.search("DW", WebDeckSites.Category.NEWS).get(0).url.equals("https://www.dw.com/en/live-tv/s-100825"),
                "DW English live video");
        require(WebDeckSites.search("CNN", WebDeckSites.Category.MUSIC).isEmpty(), "search stays in its category");
        String[][] musicLinks = {
                {"Mureka", "https://www.mureka.ai/explore"},
                {"MusicGPT", "https://musicgpt.com/explore/playlists"},
                {"Soundverse", "https://www.soundverse.ai/playlists"},
                {"SongGPT", "https://songgpt.com/"},
                {"AudioPod AI", "https://audiopod.ai/radio/"},
                {"Anghami", "https://play.anghami.com/home"},
                {"Audius", "https://audius.co/trending"},
                {"Mixcloud", "https://www.mixcloud.com/genres/"},
                {"IDAGIO", "https://app.idagio.com/discover"},
                {"Presto Music", "https://streaming.prestomusic.com/"},
                {"LINE MUSIC", "https://music.line.me/webapp/today"},
                {"QQ Music", "https://y.qq.com/"},
                {"Free Music Archive", "https://freemusicarchive.org/genres"},
                {"hearthis.at", "https://hearthis.at/"},
                {"LivePhish", "https://plus.livephish.com/"},
                {"Qobuz", "https://play.qobuz.com/"},
                {"Deezer", "https://www.deezer.com/"},
                {"Udio", "https://www.udio.com/"},
                {"iHeartRadio", "https://www.iheart.com/radio/"},
                {"TuneIn", "https://tunein.com/radio/home/"},
                {"SiriusXM", "https://siriusxm.com/player"}
        };
        for (String[] link : musicLinks) {
            require(WebDeckSites.search(link[0], WebDeckSites.Category.MUSIC).stream()
                    .anyMatch(site -> site.name.equals(link[0]) && site.url.equals(link[1])),
                    "official MUSIC link: " + link[0]);
        }
        java.util.List<WebDeckSites.Site> music = WebDeckSites.search("", WebDeckSites.Category.MUSIC);
        require(music.get(0).name.equals("Suno") && music.get(1).name.equals("Udio"),
                "preserve the approved first Music pair");
        require(music.get(music.size() - 3).name.equals("iHeartRadio")
                && music.get(music.size() - 2).name.equals("TuneIn")
                && music.get(music.size() - 1).name.equals("SiriusXM"),
                "append radio web shortcuts after the existing Music sequence");
        require(WebDeckSites.iconKey("iHeartRadio").equals("iheartradio")
                && WebDeckSites.iconKey("TuneIn").equals("tunein")
                && WebDeckSites.iconKey("SiriusXM").equals("siriusxm"),
                "stable artwork keys for the added shortcuts");
        require(WebDeckSites.search("PixVerse", WebDeckSites.Category.VIDEO).stream()
                .anyMatch(site -> site.name.equals("PixVerse") && site.url.equals("https://app.pixverse.ai/discover/285")), "official PixVerse link");
        require(WebDeckSites.search("Hailuo AI", WebDeckSites.Category.VIDEO).stream()
                .anyMatch(site -> site.name.equals("Hailuo AI") && site.url.equals("https://hailuoai.video/ai-video-generator-trend")), "official Hailuo AI link");
        require(WebDeckSites.search("Runway Watch", WebDeckSites.Category.VIDEO).stream()
                .anyMatch(site -> site.name.equals("Runway Watch") && site.url.equals("https://watch.runwayml.com/")), "official Runway Watch link");
        require(WebDeckSites.search("KEXP", WebDeckSites.Category.MUSIC).stream()
                .anyMatch(site -> site.name.equals("KEXP") && site.url.equals("https://www.kexp.org/watch/")), "official KEXP link");
        require(WebDeckSites.search("Radio Garden", WebDeckSites.Category.MUSIC).stream()
                .anyMatch(site -> site.name.equals("Radio Garden") && site.url.equals("https://radio.garden/browse")), "official Radio Garden link");
        require(WebDeckSites.search("9GAG", WebDeckSites.Category.VIDEO).stream()
                .anyMatch(site -> site.name.equals("9GAG") && site.url.equals("https://9gag.com/")), "official 9GAG link");
        require(WebDeckSites.search("Instagram Reels", WebDeckSites.Category.VIDEO).stream()
                .anyMatch(site -> site.name.equals("Instagram Reels") && site.url.equals("https://www.instagram.com/reels/")), "official Instagram Reels link");
        require(WebDeckSites.search("IMDb Trailers", WebDeckSites.Category.VIDEO).stream()
                .anyMatch(site -> site.name.equals("IMDb Trailers") && site.url.equals("https://www.imdb.com/trailers/")), "official IMDb Trailers link");
        System.out.println("Web Deck: 134 HTTPS destinations, unique icon keys, category, exclusion and search checks passed.");
    }

    private static void require(boolean pass, String check) {
        if (!pass) throw new AssertionError(check);
    }
}
