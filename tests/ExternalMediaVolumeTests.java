package com.buddyapps.kokerqualizer;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

public final class ExternalMediaVolumeTests {
    private static int count;
    private static void check(boolean ok, String name) {
        count++;
        if (!ok) throw new AssertionError(name);
    }

    /** Inject the Android backend shape, including persisted mute and refused operations. */
    private static final class Fake implements ExternalMediaVolume.Backend {
        int min, max = 15, index = 9, writes, mutes, unmutes;
        boolean fixed, muted, ignoreMute, ignoreUnmute, refuseSet;
        public boolean fixed() { return fixed; }
        public int min() { return min; }
        public int max() { return max; }
        public int index() { return index; }
        public boolean muted() { return muted; }
        public void setIndex(int value) {
            writes++;
            if (!refuseSet) index = Math.max(min, Math.min(max, value));
        }
        public void mute() { mutes++; if (!ignoreMute) muted = true; }
        public void unmute() { unmutes++; if (!ignoreUnmute) muted = false; }
    }

    private static String source(String name) throws Exception {
        return new String(Files.readAllBytes(Paths.get("java/com/buddyapps/kokerqualizer/" + name)),
                StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws Exception {
        check(!VolumeControlPolicy.usesSystemMedia(false, false), "files/radio/podcast stay independent");
        check(VolumeControlPolicy.usesSystemMedia(true, false), "external active from any selector");
        check(VolumeControlPolicy.usesSystemMedia(false, true), "Web never has a dead slider while waiting");
        check(VolumeControlPolicy.usesSystemMedia(true, true), "Web playback uses device media");
        ExternalMediaVolume volume = new ExternalMediaVolume();
        Fake f = new Fake();
        check(volume.read(f).adjustable && volume.read(f).fraction == 0.6f, "Web slider starts at actual master media level");
        volume.slide(f, 0.2f);
        check(f.index == 3 && volume.read(f).fraction == 0.2f, "slider drives actual system media");
        volume.toggle(f);
        check(f.muted && volume.read(f).fraction == 0f && volume.read(f).muted, "mute really silences");
        volume.toggle(f);
        check(!f.muted && f.index == 3 && volume.read(f).fraction == 0.2f, "unmute returns to previous level");
        volume.slide(f, 0f);
        check(f.index == 0 && volume.read(f).muted, "drag to zero actually silences");
        volume.toggle(f);
        check(f.index == 3 && !volume.read(f).muted, "mute button restores after zero");
        volume.toggle(f);
        volume.slide(f, 0.8f);
        check(f.index == 12 && !f.muted, "drag above zero also releases system mute");
        f.index = 6;
        check(volume.read(f).fraction == 0.4f, "hardware/master changes read back in player");
        f.muted = true;
        check(volume.read(f).fraction == 0f, "outside mute read back");
        f.muted = false;
        f.ignoreMute = true;
        volume.toggle(f);
        check(f.index == 0 && volume.read(f).muted, "routes ignoring explicit mute use actual zero");
        volume.toggle(f);
        check(f.index == 6, "zero fallback restores last audible step");
        f.max = 4; f.index = 0;
        volume.toggle(f);
        check(f.index == 4, "last audible clamped after route range changes");
        Fake fresh = new Fake();
        fresh.index = 0;
        new ExternalMediaVolume().toggle(fresh);
        check(fresh.index == 1, "unknown previous index restores first audible step, not a loud default");
        Fake fixed = new Fake(); fixed.fixed = true;
        volume.slide(fixed, .1f); volume.toggle(fixed);
        check(!volume.read(fixed).adjustable && fixed.index == 9 && fixed.writes == 0 && fixed.mutes == 0,
                "no pretend writes on genuinely fixed device");
        Fake refused = new Fake(); refused.refuseSet = true; refused.muted = true;
        volume.slide(refused, 0.2f);
        check(refused.index == 9 && refused.muted && refused.unmutes == 0,
                "refused target cannot unmute at retained high level");
        Fake min = new Fake(); min.min = 2; min.index = 2;
        volume.slide(min, 0f);
        check(min.muted && volume.read(min).fraction == 0f, "nonzero minimum requests actual mute");
        volume.toggle(min);
        check(!min.muted && min.index == 2, "nonzero minimum restores actual volume");
        volume.slide(null, 1f); volume.toggle(null);
        check(!volume.read(null).adjustable, "missing AudioManager handled safely");
        Fake noUnmute = new Fake();
        noUnmute.muted = true; noUnmute.ignoreUnmute = true;
        volume.toggle(noUnmute);
        check(volume.read(noUnmute).muted, "no fake unmute if Android refuses");

        String p = source("ProPlayerPage.java");
        String v = source("ProPlayerViews.java");
        String knob = source("ProPages.java");
        check(p.contains("VolumeControlPolicy.usesSystemMedia(showingExternalPlayback, ps.subTab == PlayerStore.SUB_WEB)"),
                "both mode gates use tested routing");
        check(p.contains("externalMediaVolume.slide(mediaVolumeBackend(), fraction)"), "slider wired to external backend");
        check(p.contains("externalMediaVolume.toggle(mediaVolumeBackend())"), "mute wired to external backend");
        check(p.contains("engine.setVolume(VolumeControlPolicy.clampGain(fraction))")
                && p.contains("VolumeControlPolicy.restoreGain(ps.volumeBeforeMute)"), "independent local behavior retained");
        check(p.contains("boolean adjustable = local || (media != null && media.adjustable)"), "external slider and speaker enabled unless actual fixed/unavailable");
        check(p.contains("n.volume.setSourceUnavailable(adjustable ? null") && p.contains("n.volBtn.setEnabled(adjustable)"),
                "both portrait and landscape controls share actual readback state");
        check(p.contains("n.volume.setValue(fraction)") && p.contains("media.fraction"), "UI reads accepted level");
        check(p.contains("AudioManager.STREAM_MUSIC") && p.contains("audio.setStreamVolume(MEDIA_STREAM, value, 0)"),
                "external fallback addresses media, not communication or app gain");
        check(p.contains("R.string.player_media_volume") && v.contains("sourceLabel == null ? what : sourceLabel"),
                "accessibility describes real control target");
        check(v.contains("sourceDragCanceled = true") && v.contains("if (sourceDragCanceled)"), "mode switch cancels stale finger drag");
        check(knob.contains("AudioManager.STREAM_VOICE_CALL : AudioManager.STREAM_MUSIC"), "master's active-stream behavior unchanged");
        System.out.println("ExternalMediaVolumeTests: " + count + " passed");
    }
}
