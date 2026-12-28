# Open MP3/FLAC from Android file manager

Owner approved fixing both the orientation toolbar and Android Open with behavior after seeing AEPro absent from the chooser screenshot. The RC12 manifest exposed only MAIN/LAUNCHER; it did not register as a local audio file handler.

- Register ACTION_VIEW with DEFAULT and content:// audio MIME types plus OGG/FLAC aliases.
- Handle both new and existing activity launches. Require a specific readable content URI; reject file paths, web URLs and ungranted general content. Do not copy files or persist transient URI grants.
- Wait for the normal access gate and resumed activity, then resolve metadata with the existing library path and start the existing one-track folder queue. Current saved playlist contents are preserved; no new audio engine, gain or analyzer changes.
- 104 host policy, manifest and source checks passed for the exact file-open patch; added the same test to the existing CI harness. Android compile, actual chooser and audible MP3/FLAC playback from SD card with cold/warm launch remain to verify.

No Android version bump, build, release or Play submission in this change.
