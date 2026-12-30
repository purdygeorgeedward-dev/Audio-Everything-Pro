# Experimental AEPro Soundstage

Owner goal (Dec 30, 2026): make ordinary stereo music feel as if it fills a large, three-dimensional acoustic chamber outside the headphones. Dedicated research branch; no release or current Android playback engine modifications.

## What works now
- Real measured head-related impulse responses (HRIRs) for 8 azimuths at zero elevation, rendered as virtual stereo speakers. The measured interaural delays and level differences are retained; left side is mirrored from the symmetric source dataset.
- Separate virtual side-wall and rear-wall reflections with distinct directions and arrival delays; four orthogonally mixed damped feedback delay lines produce a diffuse late tail.
- Width chooses virtual speaker azimuth (15–75 degrees, currently nearest measured angle). Depth changes direct/reflected energy; Space selects the acoustic-room parameters (Studio, Concert Hall, Cathedral, Immersive); Amount crossfades dry/binaural output over approximately 18 ms with exact bypass after settling. Constructor precomputes/resamples the filters. Processing is stereo PCM, allocation-free, continuous across blocks, and works in-place. Headphones only; not head-tracked; does not claim separation into stems or Dolby Atmos decoding.
- Run the independent WAV audition utility with your own original or authorized music. It accepts stereo signed PCM16 WAV at 32–96 kHz, creates a new WAV without altering the input, retains its original sample rate and duration, and intentionally omits any reverberation after the original duration. For complete tail evaluation append silence to a test copy first.
- Full-scale peaks above 0.90FS are smoothly contained in the experimental wet path only; bypass is exact for normalized finite PCM. This is independent of the user's master volume, gain and EQ.

## Run
```sh
cd experiments/soundstage
javac --release 11 -d out *.java
java -cp out SoundstageTests
java -cp out SoundstageRender original-stereo.wav processed-stereo.wav 0.75 0.7 1 CONCERT_HALL
```
All controls range from 0 to 1. Compare at matched perceived loudness, on actual headphones, starting with comfortable listening volume.

## Verified Dec 30
Host Java 21 compiler using Java 11 source/target (the runtime-only JDK lacks ct.sym; Android build not requested). All tests passed at 32, 44.1, 48 and 96 kHz: correct relative arrival delay and energy, mirrored early paths, reflections, decaying late tail, depth and room variations, exact bypass, deterministic reset, arbitrary block and in-place consistency, full-scale stress bounds. 48 kHz left impulse peaks at 14 and 38 samples (approx 0.5 ms relative delay), with near/far energy ratio ~25.84 for selected 60° HRTF. 2 seconds of stereo PCM processed in 0.163 seconds on the host (illustrative, not an Android benchmark). Independent WAV utility verified on a nonmusical impulse file: 96,000 stereo frames at 48 kHz preserved with cross-ear response and no full-scale clipping. No subjective audio/device test yet.

## Integration next
AEPro currently delegates all decoding and playback to Android MediaPlayer. MediaPlayer does not provide decoded PCM samples for inserting this processor; the existing Android Virtualizer and PresetReverb are vendor effects. Do not mislabel them as this HRTF prototype. Keep the proven MediaPlayer path intact.

1. Audition user-owned stereo recordings with the standalone renderer and establish a level-matched quality target.
2. Add an **opt-in** decoded-PCM route for supported local files (MediaCodec/AudioTrack or an explicitly approved library). Preserve audio focus, pause/seek, media session, queue, resuming, audio session ID, foreground service, volume, EQ, analyzer and positional metadata. Do not change existing playback when disabled. Route errors must fall back safely without playing both streams.
3. Perform Android audio-thread, latency, gapless and sample-rate tests. Construct new parameter banks off the audio thread; crossfade old/new kernels and preserve/pre-roll compatible tails. Live room changes require this before UI wiring. Validate mute, EQ bypass, seek/stop reset, headphone disconnect and source transitions.
4. Design an owner-reviewed compact Soundstage control with Width, Depth, Space and bypass. Show the actual active state. Disable or clearly mark unsupported routes; do not offer dead controls.
5. External apps are not assumed accessible. Android audio sessions permit existing supported system effects, but not arbitrary PCM processing. Do not intercept restricted streams, loopback protected content, or claim universal systemwide HRTF. A separate supported integration must be researched and approved.

## Dataset / rights
Bill Gardner and Keith Martin. *HRTF Measurements of a KEMAR Dummy-Head Microphone*. MIT Media Laboratory, Perceptual Computing Technical Report #280, May 1994.
https://sound.media.mit.edu/resources/KEMAR.html
MIT Media Laboratory copyright 1994; the host expressly permits unrestricted use, including commercial applications, with attribution to the authors. The included PCM16 coefficients are extracted (not invented) from `diffuse.zip`, 44.1 kHz diffuse-field equalized symmetric HRIRs, `elev0/H0e015a.wav` through the selected 150-degree azimuth. Source archive SHA256: a48e73137390626ef1e45d1de6a4d98530c6aa570e71b40f7c4442241ed5fa22. The stereo music WAV used to audition must be supplied by an authorized user; the repository includes no music. Valve Steam Audio is an alternative Apache-2.0 candidate if Android integration warrants an additional native SDK; it is not included or required by this prototype.
