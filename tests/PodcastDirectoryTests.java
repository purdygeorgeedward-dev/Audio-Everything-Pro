package com.buddyapps.kokerqualizer;

import org.json.JSONObject;
import java.util.Arrays;
import java.util.List;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/** Host checks for the discovery model; no UI, network, or account required. */
public final class PodcastDirectoryTests {
    private static void require(boolean ok, String reason) {
        if (!ok) throw new AssertionError(reason);
    }

    public static void main(String[] args) throws Exception {
        // 2026-12-11: the directory is now Podcast Index; the Apple search and chart checks were removed
        // with the Apple code.
        JSONObject search = new JSONObject("{\"status\":\"true\",\"feeds\":["
                + "{\"id\":11,\"title\":\"One\",\"author\":\"Creator\",\"url\":\"https://example.com/one\"},"
                + "{\"id\":12,\"title\":\"Duplicate\",\"url\":\"https://example.com/one\"},"
                + "{\"id\":13,\"title\":\"Plain http\",\"ownerName\":\"Owner\",\"url\":\"http://example.com/plain\"},"
                + "{\"id\":14,\"title\":\"Private\",\"url\":\"https://user:password@example.com/private\"},"
                + "{\"id\":15,\"title\":\"Missing feed\"},"
                + "{\"id\":16,\"url\":\"https://example.com/untitled\"},"
                + "{\"id\":17,\"title\":\"Not a web link\",\"url\":\"ftp://example.com/feed\"},"
                + "{\"id\":22,\"title\":\"Two\",\"author\":\"\",\"url\":\"https://example.com/two\"}]}");
        List<PodcastDirectory.Show> shows = PodcastDirectory.parseFeeds(search, 40);
        require(shows.size() == 3, "Keep titled http/https feeds, drop duplicates, credentials and missing feeds");
        require(shows.get(0).id == 11 && "Creator".equals(shows.get(0).creator), "Read search metadata");
        require(shows.get(1).id == 13 && "Owner".equals(shows.get(1).creator), "Creator falls back to owner name");
        require(shows.get(2).id == 22 && "Two".equals(shows.get(2).title), "Read later results");
        require(PodcastDirectory.parseFeeds(search, 2).size() == 2, "Respect the result limit");
        java.util.ArrayList<String> rows = new java.util.ArrayList<>();
        for (int k = 1; k <= 25; k++) rows.add("{\"id\":" + k + ",\"title\":\"Show " + k + "\",\"url\":\"https://example.com/" + k + "\"}");
        List<PodcastDirectory.Show> top = PodcastDirectory.parseFeeds(
                new JSONObject("{\"feeds\":[" + String.join(",", rows) + "]}"), PodcastDirectory.CHART_SIZE);
        require(top.size() == 20 && top.get(0).id == 1 && top.get(19).id == 20,
                "Popular keeps exactly the top 20 in order");
        require(PodcastDirectory.parseFeeds(new JSONObject("{}"), 40).isEmpty(), "Empty results are safe");
        require("abaf71c02050c31e4d4e6b08c1625173af0445ba".equals(
                PodcastDirectory.authHash("key", "secret", "1700000000")), "Authorization is sha1(key+secret+time) hex");
        PodcastDirectory.configure("", "", "test");
        require(!PodcastDirectory.available(), "No key means not set up");
        List<PodcastDirectory.Show> featured = PodcastDirectory.featuredShows();
        require(featured.size() == 21, "Curated shows are available without loading the chart");
        require(featured.get(2).title.equals("Double Toasted Podcast")
                && featured.get(3).title.equals("Lore") && featured.get(4).title.equals("The Moth"),
                "New Featured choices appear in the first six");
        require(featured.stream().anyMatch(show -> show.title.equals("A Way with Words")),
                "A Way with Words is in the full Featured list");
        require(featured.stream().anyMatch(show -> show.title.equals("Area 52"))
                && featured.stream().anyMatch(show -> show.title.startsWith("American Alchemy")),
                "Both new shows are in Featured");
        require(featured.stream().anyMatch(show -> show.title.equals("The Best of Coast to Coast AM")),
                "The official public Coast to Coast AM show is in Featured");
        require(featured.stream().allMatch(show -> show.feed.startsWith("https://")),
                "Only HTTPS publisher URLs in Featured");
        // Source-integration checks keep the proactive queue at the actual Podcasts entry point.
        String pageSource = source("PodcastsPage");
        // 2026-12-26: the same rejected status label used to switch between Featured's
        // redundant guidance and Top 20/search attribution. It must not return or reserve space.
        String strings = new String(Files.readAllBytes(Paths.get("res/values/strings.xml")), StandardCharsets.UTF_8);
        String credits = new String(Files.readAllBytes(Paths.get("res/raw/notice.txt")), StandardCharsets.UTF_8);
        require(!pageSource.contains("directorySource") && !pageSource.contains("podcasts_featured_hint")
                && !pageSource.contains("podcasts_directory_source")
                && !strings.contains("podcasts_featured_hint") && !strings.contains("podcasts_directory_source"),
                "No redundant Featured/Top 20 status label or strings remain");
        require(pageSource.contains("R.string.podcasts_featured_tab")
                && pageSource.contains("R.string.podcasts_popular")
                && pageSource.contains("R.string.podcasts_results")
                && pageSource.contains("R.string.podcasts_search_hint"),
                "Collection buttons, results heading and search hint remain");
        require(pageSource.contains("empty.setText(browsing ? chartStatus : searchStatus);")
                && pageSource.contains("R.string.podcasts_directory_error")
                && pageSource.contains("R.string.podcasts_directory_not_set_up")
                && pageSource.contains("R.string.podcasts_no_matches")
                && pageSource.contains("R.string.podcasts_feed_error")
                && pageSource.contains("R.string.podcasts_empty")
                && pageSource.contains("R.string.player_loading"),
                "Genuine empty, loading and error states remain");
        require(credits.contains("Podcast search and the popular list come from Podcast Index")
                && credits.contains("https://podcastindex.org/"),
                "Podcast Index attribution remains in Credits");
        String playerSource = source("ProPlayerPage");
        String artworkSource = source("PodcastArtwork");
        String diskSource = source("PodcastCoverStore");
        require(playerSource.contains("if (sub == PlayerStore.SUB_PODCASTS) podcasts.onShown();")
                && pageSource.contains("void onShown() {") && pageSource.contains("preloadFeaturedArtwork();"),
                "Preload starts on Podcasts entry");
        require(pageSource.contains("for (PodcastDirectory.Show show : featured) requestArtwork(show.feed);")
                && pageSource.contains("Executors.newFixedThreadPool(3)")
                && pageSource.contains("!coverRequested.add(feed)"),
                "Only curated Featured shows use the bounded, deduplicated worker queue");
        require(pageSource.contains("featuredCover ? coverDisk.readFeatured(feed) : coverDisk.read(feed)")
                && diskSource.contains("!ignoreMissing && none.isFile()")
                && pageSource.contains("featuredRetryAfter.put(feed, android.os.SystemClock.elapsedRealtime() + FEATURED_COVER_RETRY_MS)"),
                "Defaults bypass old missing markers and can retry after a transient failure");
        require(artworkSource.contains("MAX_FULL_IMAGE = 8 * 1024 * 1024")
                && artworkSource.contains("MAX_IMAGE = MAX_FULL_IMAGE")
                && artworkSource.contains("loadImage(address, 384, MAX_IMAGE)")
                && artworkSource.contains("side > 8192"),
                "Larger compressed originals remain under the existing dimensions and thumbnail limits");
        require(artworkSource.contains("COVERVILLE_FEED = \"https://feeds.feedburner.com/coverville\"")
                && artworkSource.contains("COVERVILLE_FEED.equals(feed)")
                && artworkSource.contains("COVERVILLE_ASSET = \"podcast-covers/coverville.png\"")
                && pageSource.contains("PodcastArtwork.loadBundledShowCover(ctx, feed, 384)")
                && source("PlayerEngine").contains("PodcastArtwork.loadBundledShowCover(app, feed, PodcastArtwork.FULL_SIDE)")
                && source("PlayerEngine").contains("!track.art.isEmpty() && !PodcastArtwork.isBundledShowArtAddress(feed, track.art)"),
                "Coverville exact bundled default takes precedence in the grid and full show cover; episode-specific art remains");
        byte[] approvedCover = Files.readAllBytes(Paths.get("assets/podcast-covers/coverville.png"));
        byte[] coverHash = java.security.MessageDigest.getInstance("SHA-256").digest(approvedCover);
        StringBuilder hex = new StringBuilder();
        for (byte value : coverHash) hex.append(String.format("%02x", value & 0xff));
        require(approvedCover.length == 2042766
                && hex.toString().equals("6df9a4a3f2a16a72970960c151772d42e13d412dfaa0ca0d001a52dbacb27849"),
                "Bundled artwork is the exact original supplied by the owner");
        if (args.length == 2) {
            JSONObject realSearch = withFile(args[0]);
            JSONObject realChart = withFile(args[1]);
            require(!PodcastDirectory.parseFeeds(realSearch, 40).isEmpty(), "Parse recent real search results");
            require(!PodcastDirectory.parseFeeds(realChart, 40).isEmpty(), "Parse recent real trending results");
        }
        System.out.println("Podcast directory tests passed.");
    }

    private static String source(String name) throws Exception {
        return new String(Files.readAllBytes(Paths.get("java/com/buddyapps/kokerqualizer/" + name + ".java")), StandardCharsets.UTF_8);
    }

    private static JSONObject withFile(String filename) throws Exception {
        return new JSONObject(new String(Files.readAllBytes(Paths.get(filename)), StandardCharsets.UTF_8));
    }
}
