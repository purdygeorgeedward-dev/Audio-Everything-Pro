# 2026-12-25 — Complete the Radio starter-dial logo addresses

The owner requested that Radio show all station logos we can find. The current nine curated defaults were audited. RC-4 hard-coded only KROQ; other starters fell through to the directory lookup, which could give a wrong station logo (e.g. Groove Salad for SomaFM Indie Pop Rocks or another logo for KXT).

## Changes
- Keep all nine stations, names, order, streams, genre/location and bitrate unchanged. Add only exact publisher-artwork URLs for the eight remaining curated streams; keep the existing KROQ address.
- Resolve these addresses by exact stream host and channel path, including known KROQ manifest and SomaFM Indie Pop variants; unrelated channels and hosts must never inherit another station's logo. The published logo addresses take precedence over obsolete cached favicons for matching favorites and directory entries, through the existing `RadioDirectory.logoAddress` path.
- No art was generated or redrawn, nor was any image bundled into the repository. The existing memory/disk cache, thumbnail downsampling, app launch behavior, and RadioBrowser directory lookup/preload of the dynamic most-voted stations are unchanged.
- Source/identity review follows. These are third-party station marks used only to identify their respective service, not a claim of sponsorship. No audio was accessed or downloaded.

| Station | Publisher evidence / raster artwork | Verification |
|---|---|---|
| KROQ 106.7 | Existing Audacy Castfire artwork in RC-4 | Retained unchanged |
| SomaFM Indie Pop Rocks | [channel page](https://somafm.com/indiepop/) / [image](https://somafm.com/logos/400/indiepop400.png) | Publisher's 400×400 image loaded on its channel page; correct named channel |
| KEXP 90.3 | [official press page](https://www.kexp.org/about/press/) / [site icon](https://www.kexp.org/static/assets/img/KEXP_ios_safari_152px.png) | 152px image visually verified |
| KERA 90.1 | [publisher site](https://www.kera.org/) / [publisher's image CDN](https://kera-org-media-library.s3.us-west-2.amazonaws.com/wp-content/uploads/2026/10/02112359/kera-red-white-1200-675.png) | 1200×675 site social image visually verified; direct website icon challenge was not solved |
| KXT 91.7 | [publisher site](https://kxt.org/) / [site icon](https://kxt.org/wp-content/themes/kxt-joints/assets/images/apple-icon-touch.png) | 129×129 image visually verified |
| BBC World Service | [BBC image host](https://ichef.bbci.co.uk/images/ic/raw/p0kps3vt.png.webp) | Red World Service round logo visually verified |
| FIP | [Radio France identity-guide artwork provenance](https://commons.wikimedia.org/wiki/File:FIP_logo_2021.svg) / [existing raster thumbnail](https://thumb.wikimedia.org/wikipedia/commons/thumb/1/16/FIP_logo_2021.svg/250px-FIP_logo_2021.svg.png) | 250×250 publisher logo visually verified; Commons identifies source as Radio France and PD-textlogo; its direct asset host denied access |
| Radio Paradise | [publisher site](https://radioparadise.com/) / [site icon](https://radioparadise.com/apple-touch-icon.png) | 180×180 image visually verified |
| Jazz24 | [publisher site](https://www.jazz24.org/2024-01-10/welcome-to-the-new-jazz24) / [site icon](https://www.jazz24.org/apple-touch-icon.png) | 180×180 image visually verified |

Logo ownership remains with the identified station owners. These links are remote, not packaged assets. Their availability may change; existing cache limits and directory behavior remain in place for all stations outside the exact matches.

## Verification
- Executed the exact plain-Java `PlayerQueue`, updated `RadioStarterDial` and `RadioStarterDialTests` classes via Java 21 JShell (local execution, package declaration omitted for the shell). The tests printed `Radio starter dial tests passed`; the shell reported its expected preferences lock error on shutdown in the read-only environment. No Android app was built.
- Expanded `RadioStarterDialTests`: nine unique approved publisher URLs, stale Favorites override, no match for unrelated hosts, unrelated stations, non-radio tracks, and alternate Indie Pop exact channel; retain default ordering/deduplication checks.
- Verified the existing `RadioDirectory.logoAddress` and prefetch path prioritizes the known address for starter rows, saved favorites and exact matching popular entries. The top 100 remain dynamic and previously cached logos still use the existing mechanism.
- Device display and live Android image fetch remain to be verified by the owner when the next build is authorized. No Android build, release, or workflow was started.
