# Next AEPro owner test — RC19 recovery

Owner direction, 2026-12-31 (Mountain Time): restore the original volume-knob launcher icon and put Settings last in the Player mode row. No Soundstage.

- Base: RC19 code 129, commit `1fe74567490807d16113bcf313ede848ab5c4256`; documentation-only follow-up `a49303523f3cfffc5166e0f315c71ddbd2e4bc01`.
- The ordinary and round adaptive launchers reference the pre-existing approved knob inset and monochrome assets. No new artwork. Leave in-app, notification and quick-tile artwork alone.
- Order: Playlist, Folders, Radio, Web, Podcasts, Settings. Shared mode bar retains stable IDs, icons, callbacks and dimensions. Applies to portrait and landscape.
- Builds 130 and 131 are rejected. No Soundstage functionality, audio-path edits, experimental assets, or settings changes are carried forward.
- Add geometry/source assertions and align visual-smoke tap order. Require original signing certificate; verify radio, local music, podcast playback and Suno/external controls, with no high-pitched whine, before distribution.
- Next free version code is at least 132. Reserve and update version metadata only when a new build is authorized. Do not submit to Google Play or publish a release without explicit owner authorization.
