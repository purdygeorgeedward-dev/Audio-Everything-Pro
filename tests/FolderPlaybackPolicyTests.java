package com.buddyapps.kokerqualizer;

public final class FolderPlaybackPolicyTests {
    private static int assertions;
    private static void check(boolean condition, String label) {
        assertions++;
        if (!condition) throw new AssertionError(label);
    }
    public static void main(String[] args) {
        // Only explicit local preference with a loaded folder queue owns the controls.
        for (int flags = 0; flags < 16; flags++) {
            boolean folders = (flags & 1) != 0;
            boolean loaded = (flags & 2) != 0;
            boolean preferred = (flags & 4) != 0;
            boolean external = (flags & 8) != 0;
            check(FolderPlaybackPolicy.keepLocal(folders, loaded, preferred, external) == (flags == 7),
                    "folder routing mask " + flags);
        }
        check(FolderPlaybackPolicy.matchesSelection("content://song/2", "content://song/2"), "exact selected song");
        check(!FolderPlaybackPolicy.matchesSelection("content://song/2", "content://song/3"), "stale row after rescan");
        check(!FolderPlaybackPolicy.matchesSelection(null, "content://song/2"), "no explicit selection");
        check(!FolderPlaybackPolicy.matchesSelection("content://song/2", null), "missing selected song");
        check(FolderPlaybackPolicy.resumeSelected(true, "content://song/2", "content://song/2"), "resume same folder track");
        check(!FolderPlaybackPolicy.resumeSelected(false, "content://song/2", "content://song/2"), "playlist track must not substitute for folder queue");
        check(!FolderPlaybackPolicy.resumeSelected(true, "content://song/1", "content://song/2"), "different folder track starts from selection");
        check(!FolderPlaybackPolicy.resumeSelected(true, null, "content://song/2"), "no current track");
        System.out.println("Folder playback policy: " + assertions + " checks passed");
    }
}
