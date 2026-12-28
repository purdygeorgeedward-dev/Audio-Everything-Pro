package com.buddyapps.kokerqualizer;

import java.util.List;
import java.util.Objects;

/** Select an actual media session, not a website guessed from a browser package. */
final class ExternalSessionPolicy {
    static final int OTHER = 0, PAUSED = 1, BUFFERING = 2, PLAYING = 3;

    static final class Snapshot {
        final Object token;
        final String track;
        final int state;
        final long started;
        final boolean keyTarget;

        Snapshot(Object token, String track, int state, long started, boolean keyTarget) {
            this.token = token;
            this.track = track;
            this.state = state;
            this.started = started;
            this.keyTarget = keyTarget;
        }
    }

    /** A new shortcut must not be represented by the old session's unchanged artwork. */
    static boolean freshAfterLaunch(Snapshot old, Snapshot current) {
        if (current == null) return false;
        boolean hasTrack = current.track != null && !current.track.isEmpty();
        if (old == null || !Objects.equals(old.token, current.token))
            return current.state >= BUFFERING || (current.keyTarget && hasTrack);
        // Some browsers omit a PLAYING state. Fresh metadata on the same browser token is
        // evidence too; a temporarily empty metadata record is not.
        if (hasTrack && !Objects.equals(old.track, current.track)) return true;
        return current.state >= BUFFERING && (current.started > old.started || old.state < BUFFERING);
    }

    /** List order is Android priority order; preserve it on equal evidence. */
    static int select(List<Snapshot> candidates, boolean allowInactive, List<Snapshot> previous, Object adoptedToken) {
        int best = -1;
        for (int i = 0; i < candidates.size(); i++) {
            Snapshot next = candidates.get(i);
            if (next == null || (!allowInactive && next.state == OTHER)) continue;
            if (previous != null && !Objects.equals(adoptedToken, next.token)) {
                Snapshot old = null;
                for (Snapshot snapshot : previous) {
                    if (snapshot != null && Objects.equals(snapshot.token, next.token)) { old = snapshot; break; }
                }
                if (!freshAfterLaunch(old, next)) continue;
            }
            if (best < 0 || better(next, candidates.get(best))) best = i;
        }
        return best;
    }

    private static boolean better(Snapshot a, Snapshot b) {
        if (a.state != b.state) return a.state > b.state;
        // A newly observed PLAYING transition beats a stale concurrently-playing session.
        if (a.state == PLAYING && a.started != b.started) return a.started > b.started;
        // For otherwise equal evidence, honor Android's media-key target.
        if (a.keyTarget != b.keyTarget) return a.keyTarget;
        return false;
    }

    private ExternalSessionPolicy() {}
}
