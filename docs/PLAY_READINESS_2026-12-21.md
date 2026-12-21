# Google Play readiness: Audio Everything Pro beta.60 → beta.61

Checked 21 December 2026, 12:50 PM–1:10 PM MST. Source checked: `release-1.0.0-beta.60` at `fdc267a` (versionCode 107, CI #79 passed at `6fa4e20`). Fixes went into beta.61 (versionCode 108) on `release-1.0.0-beta.61` and main.

Play requirements below were read on Google's own pages on 21 December 2026 (sources at the end). Nothing here was submitted, declared or accepted in Play Console.

## Verdict

The code meets Play's technical bars: target API 36, Billing Library 9.2.1, signed app bundle, no native code. Three things would have blocked or put the listing at risk, and beta.61 fixes them: no privacy policy link inside the app, bundled brand logos with no clearance, and store graphics in formats Play refuses. What is left is Play Console work that only the owner can do.

## Blockers found in beta.60 (fixed in beta.61)

1. **No privacy policy link in the app.** Play's User Data policy: "All apps must post a privacy policy link in the designated field within Play Console" and also "a privacy policy link or text within the app itself." Fixed: ⋮ menu > Privacy policy, and a Privacy policy link on the subscription screen (reachable while the app is locked). Address in `res/values/strings.xml` `privacy_policy_url` (docs/PRIVACY.md on GitHub).
2. **146 bundled brand logo files (Netflix, Disney+, NFL, NBA, Instagram and others) in the Web deck.** docs/web-deck-artwork.md said the sources "are not a representation of clearance." Play's IP policy: "We don't allow apps that infringe on others' trademarks" and advises against using "another party's trademarks, such as logos or brand names" without permission. Owner's rule: anything not cleared for commercial use gets pulled. Fixed: all 42 vector logos and 104 PNG logos deleted; tiles show the service name through the existing text fallback. The links and names stay.
3. **Store graphics not uploadable.** Play wants a 32-bit PNG icon, a 1024x500 feature graphic (required to publish), and JPEG or 24-bit PNG screenshots no more than twice as long as wide. The repo's screenshots were WebP files named .jpg, the playlist one is 2.2:1, there was no feature graphic, and the icon had no alpha channel. Fixed: `store/play-store-icon-512.png` (RGBA), `store/feature-graphic-1024x500.png` (from the owner's logo banner), `store/screenshots/*.png` (12 portrait shots; playlist left out).

Also corrected: NOTICE (in-app copy too) said cover lookup is off by default and station logos aren't shown; both are wrong in the code. PRIVACY.md said diagnostics never touch the disk; the crash logger writes `files/last-crash.txt`. The microphone explanation said "Nothing is recorded"; the noise tools record into memory, so it now says nothing is saved or sent.

## Passes (checked in the code)

| Requirement (Play, Dec 2026) | beta.60/61 |
|---|---|
| New apps and updates target API 36 since Aug 31, 2026 | targetSdk 36, compileSdk 36, minSdk 28 (app.properties) |
| Play Billing Library 8 or newer (7's deadline passed Nov 1, 2026) | 9.2.1 (tools/billing-deps/build.gradle) |
| App bundle signed with upload key | CI builds AAB with bundletool 1.18.3, signs with RELEASE_KEYSTORE secrets, validates. CI #79 produced a release-signed AAB |
| versionCode rises every upload | 108 for beta.61, above every earlier code |
| 64-bit and 16 KB page size | Not applicable: the repo has no native (.so) code. Recheck in Play Console's App bundle explorer after upload in case a library adds any |
| Subscription terms shown before purchase | Paywall shows Play's price per month and per year, "Renews automatically at the same price until you cancel," how to cancel, Restore, Manage subscription; purchases acknowledged |
| FGS types declared in the manifest | EqService `specialUse` with subtype text; PlayerService `mediaPlayback`. Draft declaration text in docs/PLAY_FGS_DECLARATION.md |
| Restricted permissions | None declared. Battery-optimization, overlay and location were removed earlier. Notification listener is not on Play's sensitive-permissions list (checked) |
| Disclosure before permission requests | First-launch walkthrough explains each permission; separate skippable prompt before notification access |
| No debug build | Release signed; no `debuggable`; `allowBackup=false`. A few `Log.d` lines in the noise tools are harmless |
| Licenses | Kokerqualizer Apache 2.0, Butterchurn MIT with own presets, Material Symbols Apache 2.0, Play Billing under the Android SDK terms; all in NOTICE and the in-app Licenses screen |

## Risks left as they are (owner's calls)

- **Paywall fails open.** When Play can't answer (no Play Store, signed out, product missing), the app opens free. Play's policy doesn't forbid this; it costs revenue only on phones without working Play billing. Kept, as on Krimble.
- **Radio station logos** are downloaded from each station's own listed address (owner, Dec 14: "That's advertising"). Lower risk than bundled art, but the same trademark question. Kept.
- **Cover lookup is on by default** and sends artist and album names to MusicBrainz. MetaBrainz's $0 plan for commercial use was pending in earlier notes. With every user on by default, check that plan's status, or switch the default off (one line: `cover_lookup_default`).
- **specialUse service.** Play: "All foreground service types are subject to review"; specialUse applies "only in limited scenarios." The ongoing notification and the declaration text help; the video is the evidence.
- **Whole app behind the subscription.** Play's subscription policy wants the listing to say "whether a subscription is required to use the app"; store/LISTING.md says so. I couldn't find a Play page on how reviewers get into a fully paywalled app; fill App content > App access with the subscription note.
- **Screenshots** in store/screenshots are converted from the repo's existing ones and may not show the current look. They are 793 px wide; Play recommends 1080 px for promotion eligibility.

## Owner's list, in order (Play Console)

1. Create the app (package `com.purdydesign.audioequalizerpro`, name Audio Everything Pro, free to download, with a subscription) and turn on Play App Signing; upload the beta.61 AAB to the closed testing track.
2. Payments profile (needed to sell subscriptions), then Monetize > Subscriptions: product `audio_eq_pro`, base plans `monthly` ($1.99) and `yearly` ($19.99), both auto-renewing. Add your own account as a license tester.
3. Privacy policy URL in App content: https://github.com/purdygeorgeedward-dev/Audio-Everything-Pro/blob/main/docs/PRIVACY.md (works while the repo is public; move it to purdy.design if the repo goes private, and change `privacy_policy_url`).
4. Data safety: draft answers in docs/PLAY_DATA_SAFETY.md. Advertising ID: not used.
5. Content rating questionnaire; Target audience (not children); App access (whole app needs the subscription); News app: no.
6. Foreground service declarations: text in docs/PLAY_FGS_DECLARATION.md; record the two videos (equalizer from the notification, player in the background) and post them unlisted.
7. Store listing: text in store/LISTING.md, icon, feature graphic and screenshots in store/.
8. Closed test: 12 testers opted in for 14 days in a row (applies to personal accounts created after Nov 13, 2023), then apply for production.
9. Tags and GitHub releases: v1.0.0-beta.61 at the release-1.0.0-beta.61 commit, source only.

## Sources (read 21 December 2026)

- Target API: https://developer.android.com/google/play/requirements/target-sdk
- Billing Library deadlines: https://developer.android.com/google/play/billing/deprecation-faq
- Closed test: https://support.google.com/googleplay/android-developer/answer/14151465
- Foreground service declarations: https://support.google.com/googleplay/android-developer/answer/13392821
- User Data policy (privacy policy, disclosure, Data safety): https://support.google.com/googleplay/android-developer/answer/10144311
- Data safety definitions: https://support.google.com/googleplay/android-developer/answer/10787469
- Graphic assets: https://support.google.com/googleplay/android-developer/answer/9866151
- Intellectual property: https://support.google.com/googleplay/android-developer/answer/9888072
- Subscriptions policy: https://support.google.com/googleplay/android-developer/answer/9900533
- Sensitive permissions (no notification listener entry): https://support.google.com/googleplay/android-developer/answer/16558241
