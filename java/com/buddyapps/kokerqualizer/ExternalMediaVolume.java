package com.buddyapps.kokerqualizer;

/** Real Android media-stream fallback for external audio. Never touches the built-in source gain. */
final class ExternalMediaVolume {
    interface Backend {
        boolean fixed();
        int min();
        int max();
        int index();
        boolean muted();
        void setIndex(int index);
        void mute();
        void unmute();
    }

    static final class State {
        final int min, max, index;
        final boolean adjustable, platformMuted, muted;
        final float fraction;
        State(int min, int max, int index, boolean fixed, boolean platformMuted) {
            this.min = min;
            this.max = max;
            this.index = index;
            this.adjustable = !fixed && max > min;
            this.platformMuted = platformMuted;
            this.muted = platformMuted || index <= 0;
            this.fraction = VolumeControlPolicy.fraction(index, min, max, muted);
        }
    }

    private int lastAudible = -1;

    State read(Backend backend) {
        if (backend == null) return new State(0, 0, 0, true, true);
        State state = new State(backend.min(), backend.max(), backend.index(), backend.fixed(), backend.muted());
        if (!state.muted) lastAudible = state.index;
        return state;
    }

    void slide(Backend backend, float fraction) {
        State old = read(backend);
        if (!old.adjustable) return;
        int target = VolumeControlPolicy.index(fraction, old.min, old.max);
        if (target == old.min && old.min > 0) {
            // Minimum is not necessarily silence; request actual mute at the left edge.
            if (!old.muted) backend.mute();
        } else if (target != old.index || (target > 0 && old.platformMuted)) {
            backend.setIndex(target);
            // Do not unmute a different retained index if Android rejected the requested level.
            if (target > 0 && backend.index() == target && backend.muted()) backend.unmute();
        }
    }

    void toggle(Backend backend) {
        State old = read(backend);
        if (!old.adjustable) return;
        if (!old.muted) {
            backend.mute();
            // Some routes implement zero volume but ignore explicit mute.
            if (!read(backend).muted && old.min == 0) backend.setIndex(0);
            return;
        }
        if (old.platformMuted) backend.unmute();
        if (read(backend).muted) {
            // Only use a real, previously audible step; otherwise the first audible step.
            int firstAudible = Math.max(1, old.min);
            int restore = Math.max(firstAudible, Math.min(old.max, lastAudible));
            backend.setIndex(restore);
            if (backend.index() == restore && backend.muted()) backend.unmute();
        }
    }
}
