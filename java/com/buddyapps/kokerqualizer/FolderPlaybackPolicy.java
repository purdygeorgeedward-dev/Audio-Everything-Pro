package com.buddyapps.kokerqualizer;

/** Routing rules for explicitly selected local folder tracks, independent of Android UI. */
final class FolderPlaybackPolicy {
    private FolderPlaybackPolicy() {}

    static boolean keepLocal(boolean folders, boolean folderLoaded, boolean preferred, boolean explicitExternal) {
        return folders && folderLoaded && preferred && !explicitExternal;
    }

    static boolean matchesSelection(String pendingKey, String selectedKey) {
        return pendingKey != null && pendingKey.equals(selectedKey);
    }

    static boolean resumeSelected(boolean folderLoaded, String currentKey, String selectedKey) {
        return folderLoaded && matchesSelection(currentKey, selectedKey);
    }
}
