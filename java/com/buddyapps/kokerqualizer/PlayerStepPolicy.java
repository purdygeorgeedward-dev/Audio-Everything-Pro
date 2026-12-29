package com.buddyapps.kokerqualizer;

/** Transport policy for the built-in Now Playing deck; external sessions are routed separately. */
final class PlayerStepPolicy {
    private PlayerStepPolicy() {}

    static boolean usesTimeStep(boolean large, boolean podcast) {
        // Deck size and orientation never turn music transport into podcast time jumps.
        return podcast;
    }

    static boolean canTimeStep(boolean hasTrack, boolean radio, long durationMs) {
        return hasTrack && !radio && durationMs > 0;
    }

    static long target(long positionMs, long durationMs, boolean forward) {
        if (durationMs <= 0) return 0;
        long pos = Math.max(0L, Math.min(durationMs, positionMs));
        return forward ? pos + Math.min(30000L, durationMs - pos) : Math.max(0L, pos - 15000L);
    }
}
