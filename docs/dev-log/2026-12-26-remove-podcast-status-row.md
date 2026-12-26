# Remove redundant podcast directory status row — 2026-12-26

George rejected the instructional line under Featured on December 24. The same TextView, `directorySource`, showed Podcast Index attribution in Top 20 and search results. Both visible variants survived the earlier cleanup.

Removed the view, its initialization, insertion, visibility/text assignments and unused strings entirely. This also removes its vertical space in every discovery state. The existing collection buttons and headings, search field, layout and artwork, My Shows, episode navigation, real loading/empty/error states and Credits attribution are unchanged.

Verification: 23 targeted source and asset checks passed, including confirmation that the exact bundled Coverville image remains SHA-256 `6df9a4a3f2a16a72970960c151772d42e13d412dfaa0ca0d001a52dbacb27849`, that no other PodcastsPage code changed, and that all actual error/empty states and Credits attribution remain. Added persistent assertions to `tests/PodcastDirectoryTests.java` and wired that existing host harness into Android CI after the core unit tests. The full Android SDK CI and on-phone visual checks await the next owner-authorized build; no CI dispatch in this commit.
