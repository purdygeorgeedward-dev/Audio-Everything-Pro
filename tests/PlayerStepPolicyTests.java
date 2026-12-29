package com.buddyapps.kokerqualizer;

public final class PlayerStepPolicyTests {
    public static void main(String[] args) throws Exception {
        check(PlayerStepPolicy.usesTimeStep(true, true));
        check(PlayerStepPolicy.usesTimeStep(false, true));
        check(!PlayerStepPolicy.usesTimeStep(true, false));
        check(!PlayerStepPolicy.usesTimeStep(false, false));
        check(PlayerStepPolicy.canTimeStep(true, false, 10877000));
        check(!PlayerStepPolicy.canTimeStep(false, false, 10877000));
        check(!PlayerStepPolicy.canTimeStep(true, true, 10877000));
        check(!PlayerStepPolicy.canTimeStep(true, false, 0));
        check(PlayerStepPolicy.target(78000, 10877000, false) == 63000);
        check(PlayerStepPolicy.target(78000, 10877000, true) == 108000);
        check(PlayerStepPolicy.target(5000, 10877000, false) == 0);
        check(PlayerStepPolicy.target(10870000, 10877000, true) == 10877000);
        check(PlayerStepPolicy.target(0, 10877000, false) == 0);
        check(PlayerStepPolicy.target(10877000, 10877000, true) == 10877000);
        check(PlayerStepPolicy.target(Long.MAX_VALUE - 10, Long.MAX_VALUE, true) == Long.MAX_VALUE);
        check(PlayerStepPolicy.target(78000, 0, false) == 0);
        // Actual playlist traversal for the Now Playing buttons, including Repeat One.
        PlayerQueue queue = new PlayerQueue(new java.util.Random(42));
        PlayerQueue.Track a = new PlayerQueue.Track(), b = new PlayerQueue.Track(), c = new PlayerQueue.Track();
        a.uri = "a"; b.uri = "b"; c.uri = "c";
        queue.setAll(java.util.Arrays.asList(a,b,c), 1);
        check(queue.next() == 2);
        check(queue.previous() == 0);
        queue.setRepeat(PlayerQueue.REPEAT_ONE);
        check(queue.next() == 2);
        check(queue.previous() == 0);
        queue.setCurrent(0);
        queue.setRepeat(PlayerQueue.REPEAT_OFF);
        check(queue.previous() == 0);
        queue.setCurrent(2);
        check(queue.next() == -1);
        String page = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("java/com/buddyapps/kokerqualizer/ProPlayerPage.java")), java.nio.charset.StandardCharsets.UTF_8);
        String engine = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("java/com/buddyapps/kokerqualizer/PlayerEngine.java")), java.nio.charset.StandardCharsets.UTF_8);
        int begin = page.indexOf("private void stepShownPlayback("), end = page.indexOf("private static long externalPosition", begin);
        String handler = page.substring(begin, end);
        check(handler.contains("PlayerStepPolicy.usesTimeStep(large, engine.onPodcast())"));
        check(handler.contains("engine.seekTo(PlayerStepPolicy.target("));
        check(handler.contains("engine.next();") && handler.contains("engine.previousTrack();"));
        check(handler.contains("skipToNext();") && handler.contains("skipToPrevious();"));
        begin = engine.indexOf("void previousTrack()");
        end = engine.indexOf("private void stepStation(", begin);
        String back = engine.substring(begin, end);
        check(!back.contains("seekTo(") && back.contains("folderQueue.previous()") && back.contains("queue.previous()"));
        System.out.println("27 transport/playlist policy and routing checks passed");
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Player step policy mismatch");
    }
}
