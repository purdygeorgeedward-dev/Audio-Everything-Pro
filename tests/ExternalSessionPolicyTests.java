package com.buddyapps.kokerqualizer;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class ExternalSessionPolicyTests {
    private static int count;
    private static ExternalSessionPolicy.Snapshot s(String token, String track, int state,
                                                    long start, boolean key) {
        return new ExternalSessionPolicy.Snapshot(token, track, state, start, key);
    }
    private static void check(String name, int expected, boolean inactive,
                              List<ExternalSessionPolicy.Snapshot> before, Object adopted,
                              ExternalSessionPolicy.Snapshot... current) {
        int actual = ExternalSessionPolicy.select(Arrays.asList(current), inactive, before, adopted);
        if (expected != actual) throw new AssertionError(name + ": expected " + expected + ", got " + actual);
        count++;
    }
    private static String source(String path) throws java.io.IOException {
        return new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(path)),
                java.nio.charset.StandardCharsets.UTF_8);
    }
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        count++;
    }
    public static void main(String[] args) throws Exception {
        int p = ExternalSessionPolicy.PLAYING, b = ExternalSessionPolicy.BUFFERING;
        int q = ExternalSessionPolicy.PAUSED, o = ExternalSessionPolicy.OTHER;
        ExternalSessionPolicy.Snapshot suno = s("browser-A", "Suno: song A", p, 100, true);
        ExternalSessionPolicy.Snapshot youtube = s("browser-B", "YT Music: song B", p, 200, false);
        List<ExternalSessionPolicy.Snapshot> launch = Collections.singletonList(suno);
        check("no evidence after shortcut: hide prior track", -1, true, launch, null, suno);
        check("new playing session beats old stale playing", 1, true, launch, null, suno, youtube);
        check("new buffering session beats explicitly excluded old playing", 1, true, launch, null,
                suno, s("browser-B", "", b, 0, false));
        check("new paused session is not a confirmed handoff", -1, true, launch, null,
                suno, s("browser-B", "track", q, 0, false));
        check("same browser token updated metadata", 0, true, launch, null,
                s("browser-A", "YT Music: song B", p, 100, true));
        check("browser reports new metadata with no PLAYING state", 0, true, launch, null,
                s("browser-A", "YT Music: song B", o, 100, true));
        check("key target with new metadata and no PLAYING state", 1, true, launch, null,
                suno, s("browser-B", "YT Music: song B", o, 0, true));
        check("same browser temporarily missing metadata waits", -1, true, launch, null,
                s("browser-A", "", p, 100, true));
        check("same token new playback start", 0, true, launch, null,
                s("browser-A", suno.track, p, 210, true));
        check("adopted session remains after paused", 1, true, launch, "browser-B",
                suno, s("browser-B", youtube.track, q, 200, false));
        check("adopted buffering survives with stale old playing", 1, true, launch, "browser-B",
                suno, s("browser-B", "", b, 0, false));
        check("adopted stopped source can be shown and resumed", 1, true, launch, "browser-B",
                suno, s("browser-B", youtube.track, o, 200, false));
        check("vanished new source does not revive stale old", -1, true, launch, "browser-B", suno);
        check("old source genuinely restarts and is eligible", 0, true, launch, "browser-B",
                s("browser-A", "Suno: song C", p, 300, true), youtube);
        check("switch back snapshot includes both former sources", -1, true,
                Arrays.asList(suno, youtube), null, suno, youtube);
        check("another previously active session is NOT proof of new playback", -1, true,
                Arrays.asList(suno, youtube), null, youtube, suno);
        check("same browser token paused to playing", 0, true,
                Collections.singletonList(s("browser-A", suno.track, q, 100, true)), null, suno);
        check("fresh source from empty baseline", 0, true, Collections.emptyList(), null, youtube);
        check("actual playing ahead of buffering without a shortcut", 1, true, null, null,
                s("x", "", b, 900, true), youtube);
        check("newest observed playback wins stale list order", 1, true, null, null, suno, youtube);
        check("media key target resolves equal starts", 1, true, null, null,
                s("x", "song x", p, 0, false), s("y", "song y", p, 0, true));
        check("Android priority breaks ties", 0, true, null, null,
                s("x", "", p, 0, false), s("y", "", p, 0, false));
        check("null or inaccessible controller ignored", 1, true, null, null, null, youtube);
        check("paused browser retained normally", 0, true, null, null, s("x", "song", q, 0, false));
        check("inactive browser retained in Web", 0, true, null, null, s("x", "song", o, 0, false));
        check("inactive browser suppressed for playing-only selection", -1, false, null, null,
                s("x", "song", o, 0, false));
        check("no controllers", -1, true, null, null);
        // Entry-point wiring guards. The Android build and real browser playback are separate gates.
        String root = "java/com/buddyapps/kokerqualizer/";
        String deck = source(root + "ProWebDeck.java");
        String player = source(root + "ProPlayerPage.java");
        String listener = source(root + "KokerMediaListenerService.java");
        require(deck.indexOf("externalSnapshots(activity)") >= 0
                        && deck.indexOf("externalSnapshots(activity)") < deck.indexOf("activity.startActivity(link)"),
                "snapshot before actual shortcut launch");
        require(deck.contains("onOpened.accept(url, before)"), "successful launch reports the snapshot");
        require(player.contains("this::onWebShortcutOpened"), "real Web selector uses handoff observer");
        require(player.contains("getExternalController(ctx, webHandoff, adoptedWebSession)"),
                "display and commands share handoff selection");
        require(player.contains("shownExternalSession.equals(current.getSessionToken())"),
                "commands require displayed token, not just package name");
        require(player.contains("java.util.Objects.equals(fresh.track, shownExternalSnapshot.track)"),
                "same-token track change does not receive commands for old display");
        require(player.contains("if (!showingExternalPlayback) updateTime()"),
                "unfocused external timeline does not become local timeline");
        require(player.contains("adoptedWebSession = external.getSessionToken()"),
                "adopted source remains available after pausing");
        require(player.contains("n.art.setArt(art, false)"), "artwork refreshes from selected metadata");
        require(listener.contains("ExternalSessionPolicy.select(candidates, allowInactive, previous, adopted)"),
                "platform controller selection uses tested policy");
        require(listener.contains("getMediaKeyEventSession()"), "honor Android target when available");
        System.out.println("ExternalSessionPolicyTests: " + count + " passed");
    }
}
