# 4789 TV 0.2.92

December 18, 2026 · build 191

Major runtime performance, cold-start reliability, caching, and large-collection navigation improvements while retaining all bundled Cineorgasm collections and 0.2.91 features.

## Highlights

- **Reliable cold-start sources:** Hydrates cached add-on manifests from disk before publishing services and hydrates public/private snapshots in parallel.
- **Isolated Image vs. API network pools:** Poster grids no longer starve metadata, ratings, or stream add-on requests, and add-on traffic enforces `followRedirects = false` for credential safety.
- **Faster Play & Sources:** Pre-warms stream add-ons in parallel with metadata, shares/deduplicates in-flight & recent add-on stream responses between Detail and Play, precompiles per-row stream regexes, and raises DMM check concurrency.
- **5,000-poster Letterboxd collections & D-pad focus:** Eliminates full-table Room scans for Watchlist/Favorites, bounds background filter enrichment, expands Letterboxd detail cache to 8,192 entries, and hardens `GridRowFocus` with layout-aware wait + fallback focus recovery.
- **Smoother UI scrolling:** Marks `HomeCard` `@Immutable` for Compose skipping and launches Detail ratings in parallel.
