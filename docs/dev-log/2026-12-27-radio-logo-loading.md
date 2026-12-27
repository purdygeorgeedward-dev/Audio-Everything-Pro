# Radio logo transfer and preload — 2026-12-27

George confirmed RC7 build 117, Indie Pop Rocks blank in the Internet Radio Player. Official logo https://somafm.com/logos/400/indiepop400.png returns HTTP 200 with the app's User-Agent and contains 544,991 bytes (400 × 400 PNG). RC7 readAll rejected every response exceeding 524,288 bytes. This conclusively explains rejection of the official PNG, regardless of successful URI mapping. The owner explicitly directed doubling the limit.

- RadioLogoPolicy reads up to 1 MiB and rejects any extra byte; no increase to the 512 px decode, 128 KiB disk item or 16 MiB disk-cache limits.
- Preload the existing nine curated logo URLs when the default Radio list opens, independently of Radio Browser refresh. Use the existing disk/memory cache, retry missing starter logos once, and allow a new pass on a later visit after a minute. No artwork generated, bundled or substituted.
- PlayerEngine uses its artwork worker for radio artwork rather than delaying stream opening; a failed selection gets two delayed retries (2 then 10 seconds) unless the artwork generation has changed. Use cached thumbnail if full resolution is temporarily unavailable.
- Retain the exact approved artwork and station order, playback, layouts and previous fixes.

Local verification: retrieved the original raster and passed it byte-for-byte through the production transfer helper (no audio accessed); logo limit and backoff tests passed; starter dial tests passed; 327 radio-column and 477 existing player geometry/source assertions passed. Android compile, signing, bundle validation and CI regression tests passed in [CI #93](https://github.com/purdygeorgeedward-dev/Audio-Everything-Pro/actions/runs/52117190843); device display/gestures are pending.
