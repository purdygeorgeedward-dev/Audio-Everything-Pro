# Play Console: Data safety answers (draft, 2026-12-21)

Draft answers for Play Console > App content > Data safety, worked out from the beta.61 code.
The owner reviews, changes and submits them. Google's definitions (Play Console Help, "Provide
information for Google Play's Data safety section", read 2026-12-21): "collect" means the app
sends data off the phone, including through libraries; "share" means passing collected data to a
third party; a transfer the user starts and expects is not counted as sharing.

| Question | Suggested answer | Why (code) |
|---|---|---|
| Does the app collect or share any of the required user data types? | Yes | Search words go to Radio Browser and Podcast Index; artist and album names go to MusicBrainz |
| Is all user data encrypted in transit? | Yes | Radio Browser, Podcast Index, MusicBrainz and Cover Art Archive are called over HTTPS. Radio streams and podcast feeds can be plain http, but they carry no user data |
| Can users request that data is deleted? | Not applicable / no account | No account and no server of the project's; nothing is stored off the phone |
| App activity > In-app search history | Collected; not shared; optional; purpose App functionality | The words typed in Radio and Podcasts search |
| App activity > Other actions (artist and album names for cover lookup) | Collected; not shared; optional; purpose App functionality | `OnlineCoverArt`; on by default, can be turned off in Player > Settings. Owner's call whether to list it here or under another type |
| Financial info > Purchase history | Not collected | The app reads the subscription state from Google Play on the phone and sends it nowhere |
| Audio (microphone) | Not collected | Visualizer, measurement and noise tools process audio in memory only; nothing leaves the phone |
| Crash logs / diagnostics | Not collected | The crash report stays in private storage on the phone |
| Device or other IDs, location, contacts, files | Not collected | No such code |

Advertising ID declaration (App content > Advertising ID): the app does not use the advertising ID.
The Play Billing Library does not add the AD_ID permission (checked in the merged manifest step of
build-apk.sh; recheck in Play Console's App bundle explorer after upload).
