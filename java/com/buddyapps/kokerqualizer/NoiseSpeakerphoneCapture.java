package com.buddyapps.kokerqualizer;

import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Build;
import android.util.Log;

/** Owns the phone communication route and temporary media mute for one capture. */
final class NoiseSpeakerphoneCapture implements AutoCloseable {
    private static NoiseSpeakerphoneCapture active;
    private final AudioManager manager;
    private boolean restoreMedia, restoreMode, releaseDevice, previousSpeaker;
    private int speakerId = -1;

    static final class Unavailable extends RuntimeException {
        Unavailable() { super("Speakerphone mic with muted media is unavailable"); }
        Unavailable(RuntimeException cause) { super(cause); }
    }

    private NoiseSpeakerphoneCapture(AudioManager manager) { this.manager=manager; }

    static synchronized NoiseSpeakerphoneCapture open(AudioManager manager) {
        if (active!=null || manager==null) throw new Unavailable();
        NoiseSpeakerphoneCapture capture=new NoiseSpeakerphoneCapture(manager);
        try {
            capture.begin();
            active=capture;
            return capture;
        } catch (RuntimeException e) {
            capture.release();
            if (e instanceof Unavailable) throw e;
            throw new Unavailable(e);
        }
    }

    private void begin() {
        // Never take the audio mode away from an active call or another communication app.
        if (manager.getMode()!=AudioManager.MODE_NORMAL) throw new Unavailable();
        if (!manager.isStreamMute(AudioManager.STREAM_MUSIC)) {
            restoreMedia=true;
            manager.adjustStreamVolume(AudioManager.STREAM_MUSIC,AudioManager.ADJUST_MUTE,0);
        }
        if (!manager.isStreamMute(AudioManager.STREAM_MUSIC)) throw new Unavailable();
        if (Build.VERSION.SDK_INT < 31) previousSpeaker=manager.isSpeakerphoneOn();
        restoreMode=true;
        manager.setMode(AudioManager.MODE_IN_COMMUNICATION);
        if (manager.getMode()!=AudioManager.MODE_IN_COMMUNICATION) throw new Unavailable();

        if (Build.VERSION.SDK_INT>=31) {
            AudioDeviceInfo speaker=null;
            for (AudioDeviceInfo device:manager.getAvailableCommunicationDevices()) {
                if (device.getType()==AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) {
                    speaker=device;
                    break;
                }
            }
            if (speaker==null) throw new Unavailable();
            speakerId=speaker.getId();
            releaseDevice=manager.setCommunicationDevice(speaker);
            if (!releaseDevice) throw new Unavailable();
        } else {
            releaseDevice=true;
            manager.setSpeakerphoneOn(true);
            if (!manager.isSpeakerphoneOn()) throw new Unavailable();
        }
    }

    boolean stillActive() {
        if (manager.getMode()!=AudioManager.MODE_IN_COMMUNICATION ||
                !manager.isStreamMute(AudioManager.STREAM_MUSIC)) return false;
        if (Build.VERSION.SDK_INT<31) return manager.isSpeakerphoneOn();
        AudioDeviceInfo device=manager.getCommunicationDevice();
        return device!=null && device.getId()==speakerId;
    }

    @Override public void close() {
        synchronized (NoiseSpeakerphoneCapture.class) {
            if (active!=this) return;
            try { release(); } finally { active=null; }
        }
    }

    private void release() {
        // Release the route first, so restoring media cannot play unexpectedly via the loudspeaker.
        if (releaseDevice) try {
            if (Build.VERSION.SDK_INT>=31) manager.clearCommunicationDevice();
            else if (manager.getMode()==AudioManager.MODE_IN_COMMUNICATION)
                manager.setSpeakerphoneOn(previousSpeaker);
        } catch (RuntimeException e) { Log.w("NoiseAlignment","Could not release capture route",e); }
        if (restoreMode) try {
            if (manager.getMode()==AudioManager.MODE_IN_COMMUNICATION) manager.setMode(AudioManager.MODE_NORMAL);
        } catch (RuntimeException e) { Log.w("NoiseAlignment","Could not release communication mode",e); }
        if (restoreMedia) try {
            if (manager.isStreamMute(AudioManager.STREAM_MUSIC))
                manager.adjustStreamVolume(AudioManager.STREAM_MUSIC,AudioManager.ADJUST_UNMUTE,0);
        } catch (RuntimeException e) { Log.w("NoiseAlignment","Could not restore media mute state",e); }
    }
}
