package com.buddyapps.kokerqualizer;

import java.util.List;
import java.util.Locale;

/** File-manager Open with routing rules; independent of Android so the policy can be exercised on the host. */
final class ExternalAudioOpenPolicy {
    private ExternalAudioOpenPolicy() {}

    static boolean isAudioMime(String type) {
        if (type == null) return false;
        String normalized = type.split(";", 2)[0].trim().toLowerCase(Locale.ROOT);
        return (normalized.startsWith("audio/") && normalized.length() > "audio/".length())
                || "application/ogg".equals(normalized) || "application/x-flac".equals(normalized);
    }

    static boolean acceptsRequest(String scheme, String authority, String type, boolean readAccess) {
        return readAccess && "content".equals(scheme) && authority != null && !authority.isEmpty()
                && (type == null || isAudioMime(type));
    }

    static boolean acceptsResolvedType(String requested, String provider) {
        // An explicit audio MIME may be more precise than an absent or generic provider MIME.
        if (provider == null || "application/octet-stream".equalsIgnoreCase(provider))
            return isAudioMime(requested);
        return isAudioMime(provider) && (requested == null || isAudioMime(requested));
    }

    static boolean isMediaStoreAudio(String scheme, String authority, List<String> segments) {
        if (!"content".equals(scheme) || !"media".equals(authority)
                || segments == null || segments.size() != 4
                || segments.get(0).isEmpty() || !"audio".equals(segments.get(1))
                || !"media".equals(segments.get(2))) return false;
        try { return Long.parseLong(segments.get(3)) >= 0; }
        catch (NumberFormatException e) { return false; }
    }
}
