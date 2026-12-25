package com.buddyapps.kokerqualizer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Editorial presets. Never written to a listener's Favorites unless they tap the star. */
final class RadioStarterDial {
    private RadioStarterDial() {}

    // Publisher-issued station artwork. Use exact stream identities, not a station-name word
    // or network-wide favicon: one broadcaster may have many distinct channels.
    private static final String KROQ_LOGO =
            "https://images.castfire.com/image/647/0/0/0/0-8014739.jpg?crop=1%3A1%2Coffset-y0&size=small&width=220";
    private static final String SOMA_INDIEPOP_LOGO =
            "https://somafm.com/logos/400/indiepop400.png";
    private static final String KEXP_LOGO =
            "https://www.kexp.org/static/assets/img/KEXP_ios_safari_152px.png";
    private static final String KERA_LOGO =
            "https://kera-org-media-library.s3.us-west-2.amazonaws.com/wp-content/uploads/2026/10/02112359/kera-red-white-1200-675.png";
    private static final String KXT_LOGO =
            "https://kxt.org/wp-content/themes/kxt-joints/assets/images/apple-icon-touch.png";
    private static final String BBC_WORLD_SERVICE_LOGO =
            "https://ichef.bbci.co.uk/images/ic/raw/p0kps3vt.png.webp";
    // Publisher artwork from Radio France's identity guide, mirrored by Wikimedia
    // Commons as PD-textlogo; this is the existing 250px thumbnail, not a redraw.
    private static final String FIP_LOGO =
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/16/FIP_logo_2021.svg/250px-FIP_logo_2021.svg.png";
    private static final String RADIO_PARADISE_LOGO =
            "https://radioparadise.com/apple-touch-icon.png";
    private static final String JAZZ24_LOGO =
            "https://www.jazz24.org/apple-touch-icon.png";

    /** Also covers previously saved Favorites on the same stream, regardless of cached favicon. */
    static String publishedLogo(PlayerQueue.Track t) {
        if (t == null || !t.radio || t.uri == null) return "";
        try {
            java.net.URI uri = new java.net.URI(t.uri.trim());
            if (!("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme())))
                return "";
            String host = uri.getHost();
            String path = uri.getPath();
            if (host == null || path == null) return "";
            if ("live.amperwave.net".equalsIgnoreCase(host)
                    && ("/direct/audacy-kroqfmaac-imc".equals(path)
                    || "/manifest/audacy-kroqfmaac-imc".equals(path))) return KROQ_LOGO;
            if (host.toLowerCase(java.util.Locale.ROOT).matches("ice[1-9][0-9]*\\.somafm\\.com")
                    && path.matches("/indiepop-[0-9]+-(mp3|aac)")) return SOMA_INDIEPOP_LOGO;
            if ("kexp.streamguys1.com".equalsIgnoreCase(host) && "/kexp160.aac".equals(path))
                return KEXP_LOGO;
            if ("kera-ice.streamguys1.com".equalsIgnoreCase(host)) {
                if ("/keralive".equals(path)) return KERA_LOGO;
                if ("/kxtlive128".equals(path)) return KXT_LOGO;
            }
            if ("stream.live.vc.bbcmedia.co.uk".equalsIgnoreCase(host) && "/bbc_world_service".equals(path))
                return BBC_WORLD_SERVICE_LOGO;
            if ("icecast.radiofrance.fr".equalsIgnoreCase(host) && "/fip-midfi.mp3".equals(path))
                return FIP_LOGO;
            if ("stream.radioparadise.com".equalsIgnoreCase(host) && "/mp3-192".equals(path))
                return RADIO_PARADISE_LOGO;
            if ("knkx-live-a.edge.audiocdn.com".equalsIgnoreCase(host) && "/6285_256k".equals(path))
                return JAZZ24_LOGO;
        } catch (java.net.URISyntaxException ignored) {}
        return "";
    }

    static List<PlayerQueue.Track> stations() {
        return Arrays.asList(
                station("KROQ 106.7", "Los Angeles, US", "Alternative rock", "https://live.amperwave.net/direct/audacy-kroqfmaac-imc", "AAC", 0),
                station("SomaFM Indie Pop Rocks!", "San Francisco, US", "Indie pop", "https://ice1.somafm.com/indiepop-128-mp3", "MP3", 128),
                station("KEXP 90.3", "Seattle, US", "Eclectic music", "https://kexp.streamguys1.com/kexp160.aac", "AAC", 160),
                station("KERA 90.1", "Dallas, US", "Public news & talk", "https://kera-ice.streamguys1.com/keralive", "MP3", 64),
                station("KXT 91.7", "Dallas, US", "Music discovery", "https://kera-ice.streamguys1.com/kxtlive128", "MP3", 128),
                station("BBC World Service", "United Kingdom", "International news", "https://stream.live.vc.bbcmedia.co.uk/bbc_world_service", "MP3", 0),
                station("FIP", "France", "Eclectic music", "https://icecast.radiofrance.fr/fip-midfi.mp3?id=radiofrance", "MP3", 128),
                station("Radio Paradise", "Internet radio", "Eclectic music", "https://stream.radioparadise.com/mp3-192", "MP3", 192),
                station("Jazz24", "Seattle, US", "Jazz", "https://knkx-live-a.edge.audiocdn.com/6285_256k", "AAC", 256));
    }

    /** Exact default Radio list: curated stations first, followed by the most-voted rows. */
    static List<PlayerQueue.Track> withPopular(List<PlayerQueue.Track> starter,
                                              List<PlayerQueue.Track> popular) {
        List<PlayerQueue.Track> merged = new ArrayList<>(starter);
        Set<String> seen = new HashSet<>();
        for (PlayerQueue.Track t : starter) seen.add(t.uri);
        for (PlayerQueue.Track t : popular) if (seen.add(t.uri)) merged.add(t);
        return merged;
    }

    private static PlayerQueue.Track station(String title, String location, String genre,
                                             String url, String codec, int bitrate) {
        PlayerQueue.Track t = new PlayerQueue.Track();
        t.radio = true;
        t.title = title;
        t.location = location;
        t.genre = genre;
        t.artist = genre;
        t.uri = url;
        t.codec = codec;
        t.bitrate = bitrate;
        t.favicon = publishedLogo(t);
        return t;
    }
}
