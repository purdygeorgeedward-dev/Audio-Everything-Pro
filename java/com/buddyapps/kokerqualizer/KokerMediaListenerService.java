package com.buddyapps.kokerqualizer;

import android.content.ComponentName;
import android.content.Context;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.view.KeyEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class KokerMediaListenerService extends NotificationListenerService {
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private MediaSessionManager sessionManager;
    private boolean destroyed;
    private boolean initialSessionSnapshot;
    // Observed transitions, not polling time or track-position updates.
    private static final Map<MediaSession.Token, Long> STARTED = new ConcurrentHashMap<>();
    private final Map<MediaSession.Token, WatchedSession> externalSessions = new HashMap<>();
    private final MediaSessionManager.OnActiveSessionsChangedListener sessionsListener =
            this::updateWatchedSessions;

    @Override public void onListenerConnected() {
        super.onListenerConnected();
        MAIN_HANDLER.post(() -> {
            if (destroyed) return;
            clearWatchedSessions();
            try {
                sessionManager = getSystemService(MediaSessionManager.class);
                if (sessionManager == null) return;
                ComponentName component = new ComponentName(this, KokerMediaListenerService.class);
                sessionManager.addOnActiveSessionsChangedListener(sessionsListener, component, MAIN_HANDLER);
                initialSessionSnapshot = true;
                try { updateWatchedSessions(sessionManager.getActiveSessions(component)); }
                finally { initialSessionSnapshot = false; }
            } catch (RuntimeException ignored) {
                clearWatchedSessions();
            }
        });
    }

    @Override public void onListenerDisconnected() {
        MAIN_HANDLER.post(this::clearWatchedSessions);
        super.onListenerDisconnected();
    }

    @Override public void onDestroy() {
        destroyed = true;
        clearWatchedSessions();
        super.onDestroy();
    }

    private void clearWatchedSessions() {
        if (sessionManager != null) {
            try { sessionManager.removeOnActiveSessionsChangedListener(sessionsListener); }
            catch (RuntimeException ignored) {}
            sessionManager = null;
        }
        for (WatchedSession watched : externalSessions.values()) watched.close();
        externalSessions.clear();
        STARTED.clear();
    }

    private void updateWatchedSessions(List<MediaController> controllers) {
        if (sessionManager == null) return;
        List<MediaSession.Token> removed = new ArrayList<>(externalSessions.keySet());
        if (controllers != null) for (MediaController controller : controllers) {
            if (getPackageName().equals(controller.getPackageName())) {
                release(controller);
                continue;
            }
            MediaSession.Token token = controller.getSessionToken();
            removed.remove(token);
            WatchedSession previous = externalSessions.get(token);
            if (previous != null) {
                if (previous.controller != controller) release(controller);
                continue;
            }
            WatchedSession watched = new WatchedSession(controller);
            externalSessions.put(token, watched);
            try {
                controller.registerCallback(watched, MAIN_HANDLER);
                // Snapshot the current state, including sessions first published once playing.
                watched.onPlaybackStateChanged(controller.getPlaybackState());
            } catch (RuntimeException ignored) {
                externalSessions.remove(token);
                watched.close();
            }
        }
        for (MediaSession.Token token : removed) externalSessions.remove(token).close();
    }

    private final class WatchedSession extends MediaController.Callback {
        final MediaController controller;
        private boolean playing;

        WatchedSession(MediaController controller) { this.controller = controller; }

        @Override public void onPlaybackStateChanged(PlaybackState state) {
            if (externalSessions.get(controller.getSessionToken()) != this) return;
            // Read current state rather than allowing a queued stale callback to win.
            try { state = controller.getPlaybackState(); }
            catch (RuntimeException ignored) { return; }
            boolean nowPlaying = isPlaying(state);
            if (nowPlaying && !playing) {
                // Compare against current state so an already queued callback cannot undo
                // a successful handoff in the other direction.
                try {
                    if (!isPlaying(controller.getPlaybackState())) return;
                } catch (RuntimeException ignored) {
                    return;
                }
                playing = true;
                if (!initialSessionSnapshot) {
                    long when = state.getLastPositionUpdateTime();
                    STARTED.put(controller.getSessionToken(), when > 0 ? when : SystemClock.elapsedRealtime());
                }
                PlayerEngine local = PlayerEngine.peek();
                if (local != null) local.onExternalPlaybackStarted();
            } else {
                playing = nowPlaying;
            }
        }

        @Override public void onSessionDestroyed() {
            if (externalSessions.remove(controller.getSessionToken(), this)) close();
        }

        void close() {
            STARTED.remove(controller.getSessionToken());
            try { controller.unregisterCallback(this); }
            catch (RuntimeException ignored) {}
            release(controller);
        }
    }

    private static boolean isPlaying(PlaybackState state) {
        return state != null && state.getState() == PlaybackState.STATE_PLAYING;
    }

    /** An explicit local play may take over a controllable, actively playing session. */
    static void pausePlayingExternalMedia(Context ctx) {
        if (!hasMediaAccess(ctx)) return;
        try {
            MediaSessionManager manager = ctx.getSystemService(MediaSessionManager.class);
            if (manager == null) return;
            List<MediaController> controllers = manager.getActiveSessions(
                    new ComponentName(ctx, KokerMediaListenerService.class));
            if (controllers == null) return;
            for (MediaController controller : controllers) {
                try {
                    if (ctx.getPackageName().equals(controller.getPackageName())) continue;
                    PlaybackState state = controller.getPlaybackState();
                    if (isPlaying(state) && (state.getActions()
                            & (PlaybackState.ACTION_PAUSE | PlaybackState.ACTION_PLAY_PAUSE)) != 0) {
                        controller.getTransportControls().pause();
                    }
                } catch (RuntimeException ignored) {
                } finally {
                    release(controller);
                }
            }
        } catch (RuntimeException ignored) {
            // No listener permission or session access: leave Android audio focus in charge.
        }
    }

    public static boolean hasMediaAccess(Context ctx) {
        try {
            String flat = Settings.Secure.getString(ctx.getContentResolver(), "enabled_notification_listeners");
            if (flat == null) return false;
            ComponentName cn = new ComponentName(ctx, KokerMediaListenerService.class);
            String[] entries = flat.split(":");
            for (String entry : entries) {
                if (cn.flattenToString().equals(entry)) return true;
                int slash = entry.indexOf('/');
                String pkg = slash >= 0 ? entry.substring(0, slash) : entry;
                if (ctx.getPackageName().equals(pkg)) return true;
            }
            return false;
        } catch (Throwable t) {
            return false;
        }
    }

    // The local android.jar stub omits MediaController.release(), but the platform has it.
    private static final java.lang.reflect.Method MC_RELEASE = findReleaseMethod();

    private static java.lang.reflect.Method findReleaseMethod() {
        try { return MediaController.class.getMethod("release"); }
        catch (Throwable ignored) { return null; }
    }

    static void release(MediaController mc) {
        if (mc == null || MC_RELEASE == null) return;
        try { MC_RELEASE.invoke(mc); } catch (Throwable ignored) {}
    }

    /** Returns the controller to use; the caller MUST call {@link #release}. */
    public static MediaController getActiveController(Context ctx) {
        return getActiveController(ctx, false);
    }

    static MediaController getActiveController(Context ctx, boolean externalOnly) {
        // Keep the system-wide/local EQ selection path unchanged; only the external player
        // opts into the new Web handoff ranking.
        if (!externalOnly) return getGeneralController(ctx);
        return selectController(ctx, true, false, null, null);
    }

    private static MediaController getGeneralController(Context ctx) {
        if (!hasMediaAccess(ctx)) return null;
        List<MediaController> list = null;
        MediaController selected = null;
        try {
            MediaSessionManager mgr = ctx.getSystemService(MediaSessionManager.class);
            if (mgr == null) return null;
            list = mgr.getActiveSessions(new ComponentName(ctx, KokerMediaListenerService.class));
            if (list == null || list.isEmpty()) return null;
            for (MediaController mc : list) {
                PlaybackState state = mc.getPlaybackState();
                if (state != null && (state.getState() == PlaybackState.STATE_PLAYING
                        || state.getState() == PlaybackState.STATE_BUFFERING)) {
                    selected = mc;
                    return selected;
                }
            }
            for (MediaController mc : list) {
                PlaybackState state = mc.getPlaybackState();
                if (state != null && state.getState() == PlaybackState.STATE_PAUSED) {
                    selected = mc;
                    return selected;
                }
            }
            selected = list.get(0);
            return selected;
        } catch (Throwable unavailable) {
            selected = null;
            return null;
        } finally {
            if (list != null) for (MediaController mc : list) if (mc != selected) release(mc);
        }
    }

    /** Web mode can retain a paused/stopped session when there is no new shortcut handoff. */
    static MediaController getExternalController(Context ctx) {
        return getExternalController(ctx, null, null);
    }

    static MediaController getExternalController(Context ctx, List<ExternalSessionPolicy.Snapshot> previous, MediaSession.Token adopted) {
        return selectController(ctx, true, true, previous, adopted);
    }

    /** Snapshot all external sessions before a Web shortcut launches another source. */
    static List<ExternalSessionPolicy.Snapshot> externalSnapshots(Context ctx) {
        List<ExternalSessionPolicy.Snapshot> result = new ArrayList<>();
        if (!hasMediaAccess(ctx)) return result;
        List<MediaController> controllers = null;
        try {
            MediaSessionManager mgr = ctx.getSystemService(MediaSessionManager.class);
            if (mgr == null) return result;
            controllers = mgr.getActiveSessions(new ComponentName(ctx, KokerMediaListenerService.class));
            if (controllers != null) for (MediaController mc : controllers) {
                if (ctx.getPackageName().equals(mc.getPackageName())) continue;
                ExternalSessionPolicy.Snapshot item = snapshot(mc);
                if (item != null) result.add(item);
            }
        } catch (RuntimeException ignored) {
        } finally {
            if (controllers != null) for (MediaController mc : controllers) release(mc);
        }
        return result;
    }

    private static int policyState(PlaybackState state) {
        if (state == null) return ExternalSessionPolicy.OTHER;
        switch (state.getState()) {
            case PlaybackState.STATE_PLAYING: return ExternalSessionPolicy.PLAYING;
            case PlaybackState.STATE_BUFFERING: return ExternalSessionPolicy.BUFFERING;
            case PlaybackState.STATE_PAUSED: return ExternalSessionPolicy.PAUSED;
            default: return ExternalSessionPolicy.OTHER;
        }
    }

    static ExternalSessionPolicy.Snapshot snapshot(MediaController controller) {
        if (controller == null) return null;
        try {
            return snapshot(controller, null);
        } catch (RuntimeException unavailable) { return null; }
    }

    private static ExternalSessionPolicy.Snapshot snapshot(MediaController controller, MediaSession.Token target) {
        MediaSession.Token token = controller.getSessionToken();
        MediaMetadata md = controller.getMetadata();
        String track = "";
        if (md != null) {
            String id = md.getString(MediaMetadata.METADATA_KEY_MEDIA_ID);
            String uri = md.getString(MediaMetadata.METADATA_KEY_MEDIA_URI);
            CharSequence title = md.getDescription().getTitle();
            CharSequence artist = md.getDescription().getSubtitle();
            String album = md.getString(MediaMetadata.METADATA_KEY_ALBUM);
            // Duration alone or an empty-but-present MediaMetadata is not a new track.
            if (!android.text.TextUtils.isEmpty(id) || !android.text.TextUtils.isEmpty(uri)
                    || !android.text.TextUtils.isEmpty(title)) {
                track = java.util.Arrays.toString(new Object[]{id, uri, title, artist, album,
                        md.getLong(MediaMetadata.METADATA_KEY_DURATION)});
            }
        }
        Long started = STARTED.get(token);
        return new ExternalSessionPolicy.Snapshot(token, track, policyState(controller.getPlaybackState()),
                started == null ? 0L : started, token.equals(target));
    }

    private static MediaController selectController(Context ctx, boolean externalOnly,
            boolean allowInactive, List<ExternalSessionPolicy.Snapshot> previous, MediaSession.Token adopted) {
        if (!hasMediaAccess(ctx)) return null;
        List<MediaController> list = null;
        MediaController selected = null;
        try {
            MediaSessionManager mgr = (MediaSessionManager) ctx.getSystemService(Context.MEDIA_SESSION_SERVICE);
            if (mgr == null) return null;
            list = mgr.getActiveSessions(new ComponentName(ctx, KokerMediaListenerService.class));
            if (list == null || list.isEmpty()) return null;
            MediaSession.Token keyTarget = null;
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                try { keyTarget = mgr.getMediaKeyEventSession(); }
                catch (RuntimeException ignored) { /* Priority order remains available. */ }
            }
            List<ExternalSessionPolicy.Snapshot> candidates = new ArrayList<>();
            for (MediaController mc : list) {
                ExternalSessionPolicy.Snapshot item = null;
                try {
                    if (!externalOnly || !ctx.getPackageName().equals(mc.getPackageName()))
                        item = snapshot(mc, keyTarget);
                } catch (RuntimeException ignored) { /* One dead session must not hide the next. */ }
                candidates.add(item);
            }
            int index = ExternalSessionPolicy.select(candidates, allowInactive, previous, adopted);
            if (index >= 0) selected = list.get(index);
            return selected;
        } catch (RuntimeException unavailable) {
            return null;
        } finally {
            if (list != null) for (MediaController mc : list) if (mc != selected) release(mc);
        }
    }

    public static String getNowPlayingLabel(Context ctx) {
        MediaController mc = getActiveController(ctx);
        if (mc == null) return null;
        try {
            MediaMetadata md = mc.getMetadata();
            if (md == null) return null;
            String title = md.getString(MediaMetadata.METADATA_KEY_TITLE);
            String artist = md.getString(MediaMetadata.METADATA_KEY_ARTIST);
            if (title == null || title.trim().isEmpty()) return null;
            if (artist != null && !artist.trim().isEmpty()) {
                return "♪  " + title.trim() + "  —  " + artist.trim();
            }
            return "♪  " + title.trim();
        } catch (Throwable t) {
            return null;
        } finally {
            release(mc);
        }
    }

    public static boolean isPlayingNow(Context ctx) {
        MediaController mc = getActiveController(ctx);
        if (mc == null) return false;
        try {
            PlaybackState st = mc.getPlaybackState();
            return st != null && st.getState() == PlaybackState.STATE_PLAYING;
        } catch (Throwable ignored) {
            return false;
        } finally {
            release(mc);
        }
    }

    public static String getActivePlayingPackage(Context ctx) {
        MediaController mc = getActiveController(ctx);
        if (mc == null) return null;
        try {
            PlaybackState st = mc.getPlaybackState();
            if (st != null && (st.getState() == PlaybackState.STATE_PLAYING
                    || st.getState() == PlaybackState.STATE_BUFFERING)) {
                return mc.getPackageName();
            }
        } catch (Throwable ignored) {}
        finally { release(mc); }
        return null;
    }

    public static boolean skipNext(Context ctx) {
        MediaController mc = getActiveController(ctx);
        if (mc != null) {
            try {
                mc.getTransportControls().skipToNext();
                return true;
            } catch (Throwable ignored) {}
            finally { release(mc); }
        }
        sendTimedMediaKey(ctx, KeyEvent.KEYCODE_MEDIA_NEXT);
        return false;
    }

    public static boolean skipPrev(Context ctx) {
        MediaController mc = getActiveController(ctx);
        if (mc != null) {
            try {
                mc.getTransportControls().skipToPrevious();
                return true;
            } catch (Throwable ignored) {}
            finally { release(mc); }
        }
        sendTimedMediaKey(ctx, KeyEvent.KEYCODE_MEDIA_PREVIOUS);
        return false;
    }

    public static boolean playPause(Context ctx) {
        MediaController mc = getActiveController(ctx);
        if (mc != null) {
            try {
                PlaybackState st = mc.getPlaybackState();
                if (st != null && st.getState() == PlaybackState.STATE_PLAYING) {
                    mc.getTransportControls().pause();
                } else {
                    mc.getTransportControls().play();
                }
                return true;
            } catch (Throwable ignored) {}
            finally { release(mc); }
        }
        sendTimedMediaKey(ctx, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
        return false;
    }

    /**
     * Pause every playing media session explicitly (audit P1-2). This used to steal audio
     * focus for 350 ms to force other apps to pause; that is audio-focus griefing, it made
     * callers believe an interruption had arrived, and slow apps resumed mid-fade.
     */
    public static void pauseAllMedia(Context ctx) {
        boolean pausedAnyController = false;
        if (hasMediaAccess(ctx)) {
            try {
                MediaSessionManager mgr = (MediaSessionManager) ctx.getSystemService(Context.MEDIA_SESSION_SERVICE);
                if (mgr != null) {
                    List<MediaController> list = mgr.getActiveSessions(new ComponentName(ctx, KokerMediaListenerService.class));
                    if (list != null) {
                        try {
                            for (MediaController mc : list) {
                                try {
                                    PlaybackState st = mc.getPlaybackState();
                                    if (st != null && (st.getState() == PlaybackState.STATE_PLAYING
                                            || st.getState() == PlaybackState.STATE_BUFFERING)) {
                                        mc.getTransportControls().pause();
                                        pausedAnyController = true;
                                    }
                                } catch (Throwable ignored) {}
                            }
                        } finally {
                            for (MediaController mc : list) release(mc);
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                if (!pausedAnyController && am.isMusicActive()) {
                    // No controller paused it, so fall back to a media key. Audio focus is
                    // deliberately not touched: it is not a pause mechanism.
                    sendTimedMediaKey(ctx, KeyEvent.KEYCODE_MEDIA_PAUSE);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void sendTimedMediaKey(Context ctx, int keyCode) {
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            long downTime = SystemClock.uptimeMillis();
            am.dispatchMediaKeyEvent(new KeyEvent(downTime, downTime, KeyEvent.ACTION_DOWN, keyCode, 0));
            MAIN_HANDLER.postDelayed(() -> {
                try {
                    long upTime = SystemClock.uptimeMillis();
                    am.dispatchMediaKeyEvent(new KeyEvent(downTime, upTime, KeyEvent.ACTION_UP, keyCode, 0));
                } catch (Throwable ignored) {}
            }, 45);
        } catch (Throwable ignored) {}
    }
}

