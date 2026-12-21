package com.buddyapps.kokerqualizer;

import android.media.audiofx.NoiseSuppressor;
import android.util.Log;

/** Best-effort bypass of Android's session effect, not Samsung's hardware processing. */
final class NoiseCaptureSuppression implements AutoCloseable {
    private static final String TAG="NoiseAlignment";
    private final NoiseSuppressor effect;

    private NoiseCaptureSuppression(NoiseSuppressor effect) { this.effect=effect; }

    static NoiseCaptureSuppression attach(int sessionId) {
        try {
            if (sessionId>0 && NoiseSuppressor.isAvailable()) {
                NoiseSuppressor effect=NoiseSuppressor.create(sessionId);
                if (effect!=null) {
                    NoiseCaptureSuppression capture=new NoiseCaptureSuppression(effect);
                    capture.ensureOff();
                    return capture;
                }
            }
        } catch (RuntimeException e) {
            Log.d(TAG,"Could not access the recording session noise suppressor",e);
            return null;
        }
        Log.d(TAG,"No Android noise suppressor available for the recording session");
        return null;
    }

    boolean ensureOff() {
        try {
            if (effect.getEnabled() && effect.hasControl()) effect.setEnabled(false);
            boolean disabled=!effect.getEnabled();
            Log.d(TAG,disabled ? "Android session noise suppressor is off"
                    : "Android session noise suppressor could not be disabled");
            return disabled;
        } catch (RuntimeException e) {
            Log.d(TAG,"Could not verify recording session noise suppression",e);
            return false;
        }
    }

    @Override public void close() {
        try { effect.release(); }
        catch (RuntimeException e) { Log.d(TAG,"Could not release the recording session effect",e); }
    }
}
