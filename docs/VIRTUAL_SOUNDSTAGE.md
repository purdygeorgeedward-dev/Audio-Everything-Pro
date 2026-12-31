# Virtual Soundstage (experimental owner build 130)

Owner requested a continuously adjustable virtual acoustic chamber with accessible controls.
Source baseline is exact RC19 (build 129) plus the approved volume-knob launcher restoration and
previous separate Soundstage research. No Play track update or main-branch merge.

## Operation

Player > Settings > Virtual Soundstage, or the app Settings panel. The default is off.
Enable once while listening to ordinary local music (or before opening a track), preferably
on wired/USB headphones or stereo Bluetooth headphones. The initial MediaPlayer-to-PCM
handoff reopens the track near the previous timeline position. Once on that path, every
room change and effect bypass is applied to decoded samples while the same track continues.
The 48dp labeled standard sliders work with TalkBack and D-pad, including the equivalent
coordinates for all three draggable points. Room width 3–30 m, depth 3–40 m, height 2.4–18 m,
surface absorption 10–90%, effect 0–100%, positions 5–95% of the floor dimensions.
Four presets and Reset provide starting points. Preferences are separate from EQ presets.

The Android framework decodes supported mono/stereo local files at 32–96 kHz into PCM16;
the soundstage converts mono to stereo and renders the stereo source through two measured
horizontal HRIR pairs with continuously interpolated azimuths, geometry-derived first-order
image-source delays and directional gain, and a stable damped four-line late-reverb network.
Ceiling/floor path lengths and estimated Sabine decay respond to room dimensions.
This is an approximation (not measured room impulse responses, elevated HRTFs, individualized
head modeling, head tracking, object/stem separation, or Atmos decoding).
Geometry, filter, delay, gain and wet/dry changes are smoothed; no per-sample allocations.
A bounded output limiter protects against summed peaks. Existing volume, EQ and native reverb
remain independently adjustable through the output audio session.
A stereo Bluetooth route can also be a speaker; enable only for listening with headphones.
Status reports whether the PCM/headphone route is active, in bypass or fell back.

AudioTrack is fed by one background decoder worker; the main-thread PlayerEngine retains
the existing queue, media session, focus, foreground service and transport controls.
On unsupported formats or worker failure ordinary MediaPlayer resumes after releasing the
PCM output. With experimental routing off, subsequent tracks use the original path.
Radio, podcasts (including downloaded episodes), external media and protected streams
remain on their existing routes; their Soundstage status is not active. No new permissions.
The original prototype and its host WAV renderer remain intact under experiments/soundstage.

## Verification and owner acceptance
- Host regression suite uses deterministic nonmusical PCM and impulses at 32, 44.1, 48 and 96 kHz:
  exact settled bypass, all eleven controls affect output, dynamic updates bounded, segmentation
  independent, deterministic reset and late decay. Included in CI.
- Device test: begin with volume low, start a local file, enter either Settings entry, enable,
  check live status, drag listener and speakers, change room width/height/absorption, hear the
  change without elapsed time jumping. Verify bypass, preset switch, rotation, TalkBack adjustable
  control announcements, keyboard/D-pad, seek, pause/resume, next/previous, mute and EQ,
  headphone disconnect, route change, screen-off/background, unsupported format fallback,
  switching to podcasts/radio and other apps. Check CPU/thermal and audible artifacts on A26.
- The emulator's visual smoke runs separately from compile/package; actual headphone sound and
  physical-device transport are not established by source tests. Do not ship to closed testing
  until owner has heard and exercised the new path; build 129 remains the live candidate.
