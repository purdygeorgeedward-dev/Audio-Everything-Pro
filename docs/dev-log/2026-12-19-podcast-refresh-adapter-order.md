# Podcast Refresh crash: adapter update order

**Rule #1: Questions are not instructions.**

December 19, 2026 (El Paso) · Dot · Source fix based on the staged next-build branch (which already contains the raster fallbacks). No version bump or build in this commit.

## Report and cause

In 1.0.0-beta.57 (Android code 104) on Android 16, choosing Refresh on a podcast feed raised `IllegalStateException` in `ListView.layoutChildren()` via `PodcastsPage.showChartGrid()` and `setEmptyView()`. The page cleared the episode rows and entered the loading state before the list adapter was notified. The framework could lay out the list synchronously with the old cached count. The exception preceded the feed fetch; the report did not indicate a worker-thread mutation or a malformed feed.

## Change

Notify both the list and grid adapters on the UI thread before changing the empty view, visibility, or grid columns. Apply this order to all five view-transition call sites, including refresh, populated results, offline saved episodes, My Shows, and discovery. Remove the caller-level notifications now handled by the common transition. The fetch, playback, empty-state UI, and artwork behavior are unchanged.

## Verification

A synchronous-layout model reproduced the old stale count. Seven transition cases passed with the new order (refresh, loaded episodes, offline saved episodes, empty load, My Shows, search, and discovery). This checks notification ordering; it is not an Android run. Next device check: open a populated show, Refresh it repeatedly, check an empty/unavailable feed and saved episodes, then return to My Shows and Discover.
