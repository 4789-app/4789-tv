# 4789 TV changelog

Each release uses the same sections: New, Improved, Fixed, Update instructions, Known limitations,
Verification and Downloads. This page describes user-visible changes. Source and build details
are linked from each release.

## 0.2.92

December 18, 2026 · build 191

Major runtime performance, startup reliability, caching, and large-collection navigation improvements across the TV client.

### Improved

- **Faster cold startup & reliable sources:** Cached add-on manifests now hydrate from local storage before the first search or metadata lookup, and public/private catalog snapshots hydrate in parallel.
- **Dedicated network lanes:** Image downloads (Coil) now use an isolated HTTP dispatcher so large poster grids never starve metadata, ratings, or stream searches.
- **Faster Play & Sources:** Stream add-ons start answering immediately in parallel with metadata, pressing Play reuses already-warmed stream responses instead of starting from scratch, per-row regex parsing is precompiled, DMM link checks run with higher concurrency, and rapid arrivals coalesce cleanly.
- **Faster Detail ratings & smoother scrolling:** MDBList ratings launch in parallel as soon as an IMDb ID is known, and `HomeCard` is marked `@Immutable` to prevent unnecessary Compose recompositions.

### Fixed

- **Large (5,000+ poster) Letterboxd collections & D-pad focus:** Watchlist/Favorites queries now read only system collections instead of scanning every `collection_item` row; background filter enrichment is bounded; Letterboxd detail cache expanded to 8,192 entries; and `GridRowFocus` waits for layout attachment with automatic fallback focus recovery so remote navigation never gets stranded.
- **Redirect safety on credentialed add-on requests:** Dedicated add-on HTTP traffic disables HTTP/HTTPS redirects so private add-on URLs never leak credentials.

## 0.2.91

November 22, 2026 · build 190

The compatibility APK bundles 202 Cineorgasm liked lists and 7 lists owned by the profile.
Open **Collections** to browse the bundled snapshot.

[Release notes and download](https://github.com/4789-app/4789-tv/releases/tag/v0.2.91)

## 0.2.90

November 22, 2026 · build 189

Search catalogs and saved titles with your TV's keyboard and see results as you type.

### Improved

- Catalogs, collections, Watchlist, My Library, filters, and Live TV now search on the current screen. Back hides the keyboard and keeps the results.
- Detail icons fill when you move focus to them. Love shows green when a title is in Favorites and orange when removed.

### Fixed

- Search hides add-on entries tagged Other. The supported Series or Movie entry remains available.
- The iPhone pairing QR link opens instructions for scanning inside 4789.

### Update

Enter **5873252** in Downloader or open [4789library.com/tv](https://4789library.com/tv). Open the APK and choose **Update** over your installed app.

[Verification and downloads](https://github.com/4789-app/4789-tv/releases/tag/v0.2.90)

## 0.2.76-tamilmv-artwork — local build 175

November 19, 2026. Installed on Den TV.

### Improved

TamilMV checks exact title punctuation, cross-provider IMDb identity, release dates and known
language aliases. The topic can correct stale season data. Verified forum portraits fill
artwork gaps. The collection prioritizes visible artwork and pauses background checks when
focus moves or playback prepares.

Duologies and trilogies match a cover using the base title and first year. OK opens a
Movies picker with the confirmed feature files from one cached edition.

### Verification

The Android foundation gate, Google TV release build and lint, 4,218 unit test executions
and four native scenarios passed. The synthetic first-play scenario advanced playback after
two TorBox delays. The receiver displayed restored Haiku, Saayavanam and #Cult artwork.
Both on-device D-pad sweeps preserved focus. Frame p95 was 65 ms in both build 173 runs and
73 ms and 61 ms in the build 175 runs.

### Downloads

The APK and install receipt are under `dist/den-tamilmv-artwork-b175/` in the primary checkout.

## 0.2.70-tamilmv — local build 169

November 18, 2026. Installed on Den TV.

### Improved

TamilMV Collection uses a poster-only grid with the focused title, year and TorBox cache status
above the posters. Focus follows the title across a refreshed edition. Hold OK saves to Favorites.

### Fixed

TamilMV playback retries brief TorBox account or link delays after a cache-only add. The same
file stays selected during recovery. Retry is available in place. Empty topic responses preserve
working sources, and poster metadata updates are saved together.

### Update instructions

Build 169 updates build 168 in place.

### Verification

The Android foundation gate, optimized Google TV build and lint, 4,191 unit test executions,
and native emulator checks passed. The emulator verified layout, remote focus, edition changes,
and the episode drawer. Two debug emulator comparisons showed similar or faster first poster
paint and higher D-pad tail latency. The intermittent first-play error and its timing still need
verification with a newly refreshed live release on Den TV.

### Downloads

The local APK and installation receipt are under `dist/den-tamilmv-b169/`.

## 0.2.69-letterboxd-artwork — local build 168

November 18, 2026. Installed on Den TV.

### New

Collections and Discover can start with a direct Letterboxd portrait when its URL is already
in the list or the current session cache.

### Improved

The matching saved poster provides a fast fallback. TMDB metadata can supply a poster from
a verified title ID if needed.

### Fixed

When the preferred image fails, the grid can use the matching saved poster immediately.

### Update instructions

Build 168 updates build 167 in place.

### Known limitations

The new selection order uses direct URLs already on hand. First-time downloads still depend
on provider response times.

### Verification

Den TV downloaded and decoded matching images from three saved collections. All 192 measured
loads succeeded. The median for eight posters was 209 ms with Letterboxd first and 401 ms
with TMDB first. The Android foundation and release checks passed with 4,187 unit test
executions, and two native emulator checks passed. Den TV's installed APK matches the signed
APK. The previous Extra buttons opt-in was restored and verified after the update.

### Downloads

The local APK, benchmark and receipt are under `dist/den-letterboxd-artwork-b168/`.

## 0.2.45-player-header — local build 144

November 17, 2026. Local Den TV update; no public release upload.

### New

No new destinations or features.

### Improved

- Larger title artwork sits higher above smaller source-format marks.
- The header stays clear over the picture during pause, seeking and player-panel navigation.
- `Casting from phone` sits at the bottom-left below the controls.

### Fixed

Dolby Digital Plus and Dolby Digital use their full existing vector logos. All 15 player artwork mappings were checked.

### Update instructions

Install in place over build 143. The package ID and established signer remain the same.

### Known limitations

Physical HDR/Dolby output requires hardware validation. Format marks describe the source.

### Verification

The header source passed the Android foundation gate with 2,808 unit executions. Fresh emulator captures verify paused, seek and panel states at 1080p and 720p. Final release and installation evidence is recorded in `wiki/log.md`.

### Downloads

The local APK and installation receipt are retained under `dist/den-player-header-b144/`. No public download was published.

## 0.2.44-bugfixes — local build 143

November 17, 2026. Local Den TV update; no public release upload.

### New

No new destinations or features.

### Improved

Saved resumes can survive player navigation and allow a valid slow source to start.

### Fixed

- Catalog IDs with path delimiters open the correct Detail and Sources screens.
- Search cards recover available posters when the first artwork URL is missing or fails.
- Continue Watching can renew the exact saved file after an accepted startup fails.
- Repeated M3U entries no longer create duplicate channel or episode list keys.
- Live attempts enter Recents after playback starts. A newer cast cannot credit the older attempt.

### Update instructions

Install in place over the existing receiver. The established package ID and signer are retained.

### Known limitations

Provider errors, unsupported source codecs and external-player setup remain separate from app verification.
Physical Dolby Vision output and audible sound remain unverified in this volume-zero test session.

### Verification

Final native suite:108/108 PASS, including DTS. Android foundation:2,808 passing unit executions; separate data suite:413/413 PASS. Continue Watching11/11, PiP3/3 and Multiview2/2 pass. Den decoder/seek and optimized playback smoke pass. Installed bytes and identity were verified. Receipts and limits are recorded in `wiki/log.md`.

### Downloads

The local APK and report are retained with the Den build-143 task artifacts. No public download was published.

## 0.2.42-detail-loading — local build 141

November 16, 2026.

- Detail no longer waits for offscreen episode/cast artwork or complete metadata enrichment before showing usable information.
- Optional hero images receive a short 800 ms grace period after base metadata arrives. Slow or failed artwork uses existing fallbacks, and late updates never restore the full-screen loading cover.
- Series Play and Sources stay unavailable until episode data is usable. Background source warming starts after the page appears.
- Includes saved remote mappings and the opt-in reserved-button filter. Both Acton Link and the 4789 service remain enabled and bound after the optimized in-place update.
- Retains all production 140 features, including Multiview/PiP, DTS, Jobs, calendar/search and English subtitle search.
- Combined source gates, optimized release checks and 24 native emulator cases passed. The prior loading candidate also passed optimized tests with hero/episode HTTP responses deliberately held. Installed bytes, signer, identity and permissions were verified.
- Local APK and receipts: `dist/den-detail-loading-b141/`. Actual provider response time and deferred physical playback acceptance remain separate.

## 0.2.41-detail-subtitles — local build 140

November 16, 2026.

- Integrates all ready TV changes over the verified installed build 139 source.
- Keeps the original detail artwork visible, restores the visible description and larger logo, and places one actual service logo beside ratings.
- Retains the original standalone Play, Sources, Watchlist, Love and Trailer controls, with creator credits at the top and complete episode captions in the browser.
- Adds English-only subtitle add-on search and attachment without restarting playback.
- Includes refreshed calendar schedules, exact episode Sources and keyboard movie/series suggestions.
- Retains build 139's Multiview, PiP, DTS decoder compatibility, Jobs and off-main source preparation. All 12 native libraries are byte-identical to installed 139.
- Installed in place on Den TV. Installed bytes, signer, receiver identity, package UID, first-install time and Den TV Home 15 were verified.
- Verification: combined Android foundation and optimized release gates; 19 native emulator cases; real D-pad emulator probe; optimized-APK description, episode caption and source-return checks. Real subtitle-provider matching and physical playback acceptance remain owner checks.
- Local APK and receipts: `dist/den-all-b140/`. No public release was uploaded.

## 0.2.37-source-matching — local build 136

November 16, 2026.

- Catalog pages share saved display metadata and refresh without blanking known content. First-row posters request immediately.
- Focused titles preload their background, logo and first cast photos. Home and Detail receive progressive metadata updates.
- Saved artwork stays visible during metadata refresh. Failed Detail images retry once after trying available alternatives.
- Same-IMDb movie metadata can correct a stale release year before source matching; unrelated years remain excluded.
- Verified the installed Den TV package includes these changes and matches the signed source-matching APK. Pairing and app data were retained; the concurrent update was preserved without interrupting playback.
- Physical catalog loading times and Hugo's live artwork result remain owner acceptance checks.

## 0.2.36-loading-handoff — local build 135

November 16, 2026.

- The loading logo has a visible four-second dim-to-bright pulse without changing size.
- Detail and Sources loading screens no longer fade over the outgoing background. Known logos no longer briefly show plain title text during handoff.
- Installed the optimized Google TV update in place on Den TV. Verified the installed APK hash, signing continuity and preserved package identity.
- Pairing and app data were retained. Physical movie-loading acceptance remains with the owner.

## 0.2.35-cinematic-glass — local build 134

November 15, 2026.

- Cinematic detail layout keeps the original synopsis and clear landscape artwork, with a larger logo and compact information groups.
- Sourced Lucide icons keep their native proportions. Only the glass background expands on focus; targets and adjacent controls stay in place.
- Confirmed regional streaming-service logos appear beside ratings. Availability labels and subscription text are omitted from Detail; attribution stays in About.
- Director selection opens a grid of directing credits. Series creators have a separate label. Credit/availability lookups use the existing configured TMDB key.
- Resume and episode information stays directly beneath the play control. Plain Play remains hidden visually and available to accessibility.
- Installed in place on Den TV. Playback resumed with its position, audio and subtitle choices preserved.

## 0.2.29-den-consolidated — local build 128

- Includes the episode drawer, resume recovery, credit-aware handoff and track preferences.
- Integrates validated saved-source, remote Stop, playback ownership and source-focus repairs.
- Adds the phone add-on manager and direct manifest entry in TV Settings.

## 0.2.28-den-latest — local build 127

November 14, 2026. Consolidates the missing Watchlist/replay, player-symbol and collection-focus branches while retaining the verified audit fixes.

### New

- Save the selected playback source as a URL-free Watchlist recipe. Replay renews the chosen file and retains its resume position.
- Collection cards unfold five stable covers on focus; Reduced Motion leaves their geometry still.

### Improved

- Solid player symbols and persistent saved-source/favorite feedback.
- Cancellation-safe progress checkpoints, latest playback-intent ordering, and consistent checked DMM identity on replay.

### Update instructions and limits

This is the owner's local DenTV build. Update in place; do not uninstall or clear storage. Schema 1 upgrades to 2 with one nullable column. Public links below are unchanged. Build/package, emulator and installation checks are recorded with the local APK; they do not establish every provider, HDR/audio route or long-session outcome.

## Unreleased

### Improved

- VOD player titles use their supplied logo image inside a bounded header. Episode details, seek controls and icon buttons have separate space. Missing or failed logos keep a readable text fallback.
- Player controls use the medium Android TV icon-button size, with matching Rounded vectors and a larger focused caption. The seek bar is a clean progress line without ruler ticks, chapter marks or a vertical needle.
- Player buttons use a compact icon row with one focused caption. Episodes and Sources use distinct symbols, and full action/track names remain available to screen readers.
- The development TV player has compact smoked-glass icon controls, orange focus, green playback indicators, a clean progress line and remaining/finish time. Bare-video OK pauses or resumes; paused idle playback keeps a small pause icon.
- All episodes browses supplied seasons and episodes over the video. Sources opens a narrow side drawer, marks the playing copy in green and focuses its next displayed alternative. Long-press source details and Favorite for Play remain available. Drawer Back restores its opening control.

### Fixed

- Letterboxd Collections use the full phone list even when a small settings preview was sent later. Saved full lists can repair existing one-title previews without pairing the phone again.
- Unsupported seeks keep the current position instead of restarting a prepared, non-seekable source at zero. D-pad, seek-bar and chapter controls clear the requested-time display and explain when another source or player is needed. Preparation-time seeks and explicit restart remain available. This does not add a missing seek index or establish that every HDHub source is affected.

## 0.2.12

November 2, 2026 · version code 56

Screen changes now use brief, coordinated motion. Returning to a title keeps more of the screen state you left.

### New

- Shared opening and closing transitions for panels, menus and full-screen browse overlays.

### Improved

- Screen entry and Back use short fades and restrained movement. Main-menu destinations stay anchored.
- Live TV tabs, movie/series categories, Discover content, seasons and calendar months use bounded content fades.
- Settings waits briefly for category focus to settle. Right and OK open the selected pane immediately.
- Player controls fade and move a small distance together. The live guide fades around the existing video surface.
- Reduced Motion disables the new movement and fades, including artwork fades. Returning artwork avoids repeat disk-cache fades when already shown.

### Fixed

- Panels keep their pixels through closing while releasing focus, actions and Back handling immediately. Rapid reopen restores the prior control.
- Home retains the previous hero artwork on return from Detail.
- Detail retains loaded metadata while another screen is above it. Returning from a related title restores its card and scroll position.
- Replaced Discover catalog requests are cancelled. Old catalog cards cannot accept actions under a new category label.

### Update without losing your setup

Enter **5873252** in Downloader or open [4789library.com/tv](https://4789library.com/tv). Choose **Update**. Do not uninstall or clear storage. The application ID and established compatibility signing key are retained.

Existing sync-v2 phone builds remain compatible. This release includes no iPhone IPA.

### Known limitations

The owner requested this APK for visual testing. No physical TV is connected. Physical-remote feel, populated upgrades, cold/warm returns, fast repeated input, guide/full-screen video resizing, real providers, HDR/audio and long sessions remain owner checks. No measured improvement in current TV frame timing is claimed. The video surface, native engines and dependencies are unchanged. One earlier Sony HLS decoder fault remains unresolved.

### Verification and security

The clean Android foundation gate passed: 2,232 test executions with zero failures, errors or skips, three TV Debug flavors, lint and package-boundary checks. Optimized Release unit tests, full Sideload Release lint and all three Release APK builds passed. APK signatures, version codes, ZIP integrity, 16 KiB alignment, embedded optimization profiles and all 12 unchanged native-library entries were verified. Physical TV frame timing remains unmeasured.

This compatibility APK retains certificate SHA-256 `fe937c685e7cd2c010af76a23c6ea4be0114b0e4146b62cc917dcd19b2d43205`. Its subject remains Android Debug. It preserves update continuity and does not prove author identity. Local-network playback-control ports remain unauthenticated. See [TRUST.md](https://github.com/4789-app/4789-tv/blob/v0.2.12/4789TV/TRUST.md).

### Downloads and source code

[APK](https://github.com/4789-app/4789-tv/releases/download/v0.2.12/4789tv.apk) · [First-party source](https://github.com/4789-app/4789-tv/releases/download/v0.2.12/first-party-source.tar.gz) · [Native source](https://github.com/4789-app/4789-tv/releases/download/v0.2.12/native-corresponding-source.tar.gz) · [Provenance](https://github.com/4789-app/4789-tv/releases/download/v0.2.12/SOURCE_PROVENANCE.json) · [Checksums](https://github.com/4789-app/4789-tv/releases/download/v0.2.12/SHA256SUMS.txt)

## 0.2.11

November 2, 2026 · Android TV, Google TV and Android-based Fire TV · version code 55

Return to the right control, browse larger movie and series posters, and change episodes or sources with less backtracking.

### New

- Subtitle Appearance is available directly beside Audio and Subtitles. Its shortcut also stays at the top of the subtitle panel, above long language lists.
- The player shows reported source formats below the title, including Dolby Vision and Dolby Atmos logos when those facts are available. These describe the source; they do not confirm the television's actual HDR or audio output.
- IPTV movies offer Latest added and Title A–Z sorting. Latest added is the default and uses the provider's added timestamp. Titles without that timestamp follow dated entries.

### Improved

- IPTV movies and series use larger poster grids instead of wide rows with tiny artwork. The live guide gives more space to the video preview.
- Series details use clearer season tabs and show more synopsis text. Only overflowing descriptions need the inline “… more” link.
- Player buttons combine icons with readable labels and current values. Next episode is directly available when a following episode is known.
- Live channel startup keeps a cover until playback is ready. Physical testing is still needed to establish whether this removes the reported first-second jerks on each provider and box.

### Fixed

- Genre and Catalog picker Back/Left return to their opener. Header Back/Left moves Genre → Catalog → Anime → Series → Movies. OK opens or selects the focused control. Movies retains the normal Home exit and main-menu entry.
- Catalog Search Down leaves the keyboard for the remembered matching row. With no matches, it reaches Clear search. Delayed, empty and failed results keep header focus.
- IPTV guide category changes keep the displayed channel list in sync. Left/Back from channels returns to the active group. Back from full-screen playback preserves the selected channel and guide viewport.
- Detail Down from Play reaches seasons before episode ordering. Moving Up from episodes restores the header and title area.
- Selecting a catalog episode opens that episode's Sources. Back from a selected source restores its row and filters, so another source is easy to try. Automatic Play still uses source ranking; it does not measure which source is fastest.
- Back hides visible player controls, including when the seek bar has focus. Open panels close first; leaving playback happens after controls are hidden. Explicit Stop remains available.

### Update without losing your setup

Enter **5873252** in Downloader or open [4789library.com/tv](https://4789library.com/tv). Open the APK and choose **Update**. **Do not uninstall or clear storage.** The application ID and established compatibility signing key are retained.

Existing sync-v2 iPhone builds remain compatible. The iPhone installer source pin is updated separately; this APK publication does not include a new iPhone IPA.

### Known limitations

The exact optimized 0.2.11 APK has not been installed on a physical television in this release step. No physical receiver is connected. The owner requested publication; Onn/Fire TV remote behavior, populated upgrades, provider startup, HDR, surround sound and long sessions remain owner checks.

Earlier emulator checks validate the development builds and named navigation flows. They are not physical-device or exact Release-byte acceptance. Fast repeated input can still miss frames on other screens. One earlier Sony HLS decoder fault remains unresolved. Provider timestamps and format facts can be absent or incorrect. Stalker catch-up remains unsupported.

### Verification and security

The clean Android foundation gate passed in 2m 39s (294 tasks: 289 executed, five up-to-date): contract 10 tests, Android phone 74, and each TV Debug flavor 716. All 2,232 test executions passed with zero failures, errors or skips. Debug lint and manifest, installer-boundary, native alignment and package checks passed.

Release checks passed in 3m 56s (236 tasks: 213 executed, 23 up-to-date). Shared-data Debug and Release each passed 224 tests; Sideload Release passed 716 tests. All reported tests had zero failures, errors or skips. Full Sideload Release lint and all three optimized TV Release APKs passed.

All three optimized APKs passed version/package, non-debuggable state, compatibility signature, ZIP integrity and 16 KiB alignment checks. Embedded optimization profiles are present. All 12 native library entries match public 0.2.10; its matching native corresponding-source offer is retained. No native rebuild was performed.

The existing development-build checks include 19 Google TV Android 14 Discover cases and seven player Back cases. The Discover cases cover picker return, both header directions, type activation, delayed/empty/error responses, grid and Detail return, Home catalog-directory return and typed-search recovery. Player checks cover seek-bar/toolbar hiding, panel priority, source return, Stop and playback errors.

Public APK: **29,830,541 bytes**. SHA-256: `1604563c807b09f5c26b26e765cabad65532cafd16fdac6c2638e61faff82323`.

Compatibility certificate SHA-256: `fe937c685e7cd2c010af76a23c6ea4be0114b0e4146b62cc917dcd19b2d43205`. Its subject remains Android Debug. It preserves update continuity and does not prove author identity. Local-network playback-control ports remain unauthenticated. See [TRUST.md](https://github.com/4789-app/4789-tv/blob/v0.2.11/4789TV/TRUST.md).

### Downloads and source code

[APK](https://github.com/4789-app/4789-tv/releases/download/v0.2.11/4789tv.apk) · [First-party source](https://github.com/4789-app/4789-tv/releases/download/v0.2.11/first-party-source.tar.gz) · [Native corresponding source](https://github.com/4789-app/4789-tv/releases/download/v0.2.11/native-corresponding-source.tar.gz) · [Provenance](https://github.com/4789-app/4789-tv/releases/download/v0.2.11/SOURCE_PROVENANCE.json) · [Checksums](https://github.com/4789-app/4789-tv/releases/download/v0.2.11/SHA256SUMS.txt) · [Report an issue](https://github.com/4789-app/4789-tv/issues)

## 0.2.10

November 2, 2026 · Android TV, Google TV and Android-based Fire TV · version code 54

Move through live channels with fewer playback interruptions, keep remote focus when returning from menus, and see corrected branding.

### Improved

- Live channel preview waits for 250 ms of steady focus. Fast scrolling skips intermediate stream opens. Pressing OK still opens the selected channel immediately.
- Settings keeps visited panes ready while that screen is open. Returning to a pane restores its last control.
- The startup/navigation optimization profile now ships in every TV flavor. Opening Sources caches the covered Detail artwork while the drawer is visible.
- Dense guide rows retain their focus outline without resizing each channel on every move.

### Fixed

- Back from Settings popups returns to the original control instead of opening the main menu unexpectedly.
- Left from Live TV reaches the main menu. Guide Right reaches the program list; Left returns to the same channel.
- The first Down press in the live player guide moves focus instead of being lost during screen handoff.
- Pending focus previews cannot take playback back after Stop or a phone starts a different session.
- HLS streams include their required Media3 playback module.
- The in-app mark uses the orange/green 4789 TV logo. Adaptive icon padding keeps the complete mark visible. The TMDB badge uses the official asset geometry and colors.

### Update without losing your setup

Enter **5873252** in Downloader or open [4789library.com/tv](https://4789library.com/tv). Open the APK and choose **Update**. **Do not uninstall or clear storage.** The package ID, compatibility signing key and saved-settings storage are retained.

Sync v2 from 0.2.9 remains unchanged. Keep the matching sync-v2 iPhone app for settings/catalog transfer. This APK release does not require a new phone protocol.

### Known limitations

The owner will install the final 0.2.10 APK manually. Its exact signed bytes have not been installed on a physical TV in this release step. Earlier measurements used accepted 0.2.9 development packages on one Sony with synthetic local data. Onn/Google TV, Fire TV, populated upgrades, real providers, HDR, surround sound and long sessions still need owner checks.

Settings and the standalone guide still show missed frames under fast repeated remote input. The live-preview improvement is not a claim that every screen is smooth. The small preview needs physical confirmation; screenshots alone did not establish its appearance. One extended Sony HLS run hit a decoder fault whose cause remains unresolved. Stalker catch-up remains unsupported.

### Verification and security

The clean Android foundation gate passed: contract 10 tests, Android phone 74, and each TV Debug flavor 707. Shared-data Debug and Release each passed 224 tests. Sideload Release passed 707 tests and its full lint gate. All reported tests had zero failures, errors or skips. All three optimized TV Release APKs built successfully.

All three APKs passed version/package, non-debuggable state, compatibility signature, ZIP integrity and 16 KiB alignment checks. Their optimization profiles are present. All 12 native library entries match public 0.2.9; its matching native source archive is retained. No native rebuild was performed.

Public APK: **29,800,953 bytes**. SHA-256: `1803640652268ea089a85b36fbf6ed7f0b137172e078b4ae210423251c7f9900`.

Earlier controlled live-preview comparisons reduced the 95th-percentile frame time from 250–300 ms to 23–29 ms on the tested route. That is about a 90% reduction in the long frame-time tail. It is one synthetic workload on one device, not a general device benchmark. Settings/menu focus, guide pane return, immediate OK, Stop and phone takeover were checked separately.

The APK preserves compatibility certificate SHA-256 `fe937c685e7cd2c010af76a23c6ea4be0114b0e4146b62cc917dcd19b2d43205`. Its subject remains Android Debug; it preserves update continuity and does not prove author identity. Playback-control ports remain unauthenticated on the trusted local network. Settings/catalog sync v2 is separate. See [TRUST.md](https://github.com/4789-app/4789-tv/blob/v0.2.10/4789TV/TRUST.md).

### Downloads and source code

[APK](https://github.com/4789-app/4789-tv/releases/download/v0.2.10/4789tv.apk) · [First-party source](https://github.com/4789-app/4789-tv/releases/download/v0.2.10/first-party-source.tar.gz) · [Native corresponding source](https://github.com/4789-app/4789-tv/releases/download/v0.2.10/native-corresponding-source.tar.gz) · [Provenance](https://github.com/4789-app/4789-tv/releases/download/v0.2.10/SOURCE_PROVENANCE.json) · [Checksums](https://github.com/4789-app/4789-tv/releases/download/v0.2.10/SHA256SUMS.txt) · [Report an issue](https://github.com/4789-app/4789-tv/issues)

## 0.2.9

November 1, 2026 · Android TV, Google TV and Android-based Fire TV · version code 53

Keep the cinematic interface from 0.2.7 while strengthening playback ownership, saved-source identity and private setup cleanup.

### Improved

- Playback, retry, seek, recording and live-preview jobs check that they still own the current session before applying late results.
- Provider input, receiver requests, artwork decode and cached metadata have explicit bounds. Repeated catalog revision checks retain only small replay metadata.
- Full player-menu labels remain available for reading and accessibility. Episode dates include the year. Same-named catalog providers retain distinct stable keys.

### Fixed

- Catalog contents and their authenticated replay counter share one atomic save. Settings, catalog and disconnect actions use the same effective replay floor.
- Setup removal waits for private cleanup. Failed cleanup reports an error and blocks replacement setup, including direct Stremio import.
- Trusted phone sync v2 authenticates receiver identity and revision. Changed revisions and old v1 messages are rejected. Existing paired keys remain usable.
- Source cache classification respects negative markers, exact file indices and episode boundaries. A known missing episode cannot silently choose a different file.
- Late playback, guide, subtitle, profile and provider results cannot replace newer owned state. Cancelled subtitle and recording operations cancel their network calls.
- Live recording details observe updated channel state. Existing navigation, focus, artwork and source-display refinements remain included.

### Update instructions

Enter **5873252** in Downloader, or open [4789library.com/tv](https://4789library.com/tv). Choose **Update** over the installed app. **Do not uninstall or clear storage.** Update the matching iPhone app too before sending settings or catalogs; both ends require sync v2. Existing saved trust keys remain valid. Revoked trust or a legacy replay counter that prevents new sync may require pairing again. Keep TV storage.

### Known limitations

Physical Onn/Google TV and Fire TV acceptance remains owner testing. Visual quality, remote behavior, upgrades, provider playback and measured smoothness are not established by source review or automated checks. Stalker catch-up remains unsupported. The Play-flavor local build is not a Play Store submission.

The compatibility certificate retains the Android Debug subject. Local-network playback-control ports remain unauthenticated; trusted settings/catalog sync is a separate authenticated protocol. See [TRUST.md](TRUST.md).

### Verification

The full Android foundation gate passed: contract 10 tests, Android phone 74, and each TV Debug variant 707, all with zero failures. All three TV Debug lint gates and manifest, installer-boundary, native-library and 16 KiB checks passed. Shared-data Debug and Release each passed 224 tests; TV Sideload Release passed 707 tests and its full lint gate. All reported tests had zero failures. Final packaging results and exact checksums are recorded in the versioned release assets.

### Downloads

[APK](https://github.com/4789-app/4789-tv/releases/download/v0.2.9/4789tv.apk) · [First-party source](https://github.com/4789-app/4789-tv/releases/download/v0.2.9/first-party-source.tar.gz) · [Native source](https://github.com/4789-app/4789-tv/releases/download/v0.2.9/native-corresponding-source.tar.gz) · [Provenance](https://github.com/4789-app/4789-tv/releases/download/v0.2.9/SOURCE_PROVENANCE.json) · [Checksums](https://github.com/4789-app/4789-tv/releases/download/v0.2.9/SHA256SUMS.txt)

## 0.2.7

October 30, 2026 · Android TV, Google TV and Android-based Fire TV · version code 51

Find content, choose sources and control playback with clearer focus, calmer artwork and more reliable return paths.

### New

- Home shows Play or Resume beside Details. Series Play selects an available episode from the title's progress and metadata. Sources remains available.
- The main live controls show supplied Now and Next information. Subtitle settings include a short appearance example.
- Hold OK on an editable collection to reach Move and other options with an ordinary remote.

### Improved

- Full-width, top-aligned landscape artwork keeps its natural ratio. Stronger text-region shading, bounded logos and synopsis, and quieter poster fallbacks improve the Home and Detail composition.
- White outlines show remote focus. Orange marks primary actions and saved choices. Green marks positive facts such as Cached. Technical badges and ordinary controls use neutral surfaces.
- Movie and series details have clearer facts, steady rating/action areas, visible Watchlist state, episode information and remembered season, order and focus.
- Sources has aligned quality, readiness, language, audio and size information. Compatibility cautions remain visible. Filters, episode choices and return positions are retained.
- Player controls give direct access to Audio, Subtitles and Sources. Seeking shows the destination time. Opening, buffering, errors and Next Episode retain the media identity and useful recovery actions.
- Live TV has clearer guide rows, channel logos, Favorites Now/Next, recording status, source forms and Multiview sound ownership. Search results name their content type.
- Search, Calendar, Collections and Settings retain more context when returning from a child screen. Setup, saved credentials and job status use more precise text.
- Artwork reads and metadata disk storage are bounded. Rating parsing and new live-guide preparation run off the UI thread. Diagnostic batches append without rereading the full file.

### Fixed

- Browse catalogs → choose catalog → Back returns to the catalog directory with its query and selection. Choosing Home clears the nested catalog view.
- Back closes the deepest open panel first. At a main destination it returns Home; Back on Home exits.
- Changing catalog filters clears results from the previous selection. Catalog search no longer moves focus out of editing when matches return.
- Shared focus outlines draw inside their bounds, protecting all four edges in clipped lists. The historical Sources mockup also has its scroll-origin defect corrected.
- Changing a source for the same episode retains its current playhead. A different title does not inherit that position.
- Pending Home Play and Next Episode work is cancelled or rejected when superseded. Stop, leaving Player and replacement playback cannot let an obsolete next-episode result reclaim the screen.
- Metadata errors preserve known title artwork and offer Retry. Broken title logos fall back to readable text.

### Update without losing your setup

Enter **5873252** in Downloader or open [4789library.com/tv](https://4789library.com/tv). Open the APK and choose **Update** over the installed app. **Do not uninstall or clear storage.**

Package ID, compatibility signing key, library schema and saved-settings storage are retained. Earlier TorBox Library, exact saved-file playback, paired Library/TamilMV transfer and single-session live preview remain included.

### Known limitations

No app tests, full lint gate, benchmarks, simulator runs or physical-device acceptance were run for 0.2.7, at the owner's request. Visual quality, remote behavior, artwork sharpness, in-place upgrade and smoothness require the owner's Onn/Google TV and Fire TV checks. Source review and successful packaging do not establish measured performance or runtime correctness.

Artwork, guide data, source readiness, codecs, HDR and audio depend on the configured providers and device. Cast-name search uses the existing title search; it is not a guaranteed actor filmography. The subtitle appearance example does not reproduce every subtitle font. No new EPG grid engine, recording engine, decoder or provider stream was added.

### Verification and security

Both optimized Sideload Release and Google TV Release APKs were compiled and packaged. The public APK is the Sideload compatibility variant, supporting Android 9/API 28 and Android-based Fire OS 7 or later. Packaging checks cover version, signing continuity, archive integrity, source mapping and native-library continuity. These are not app tests.

APK: **29,144,838 bytes**. SHA-256:

```text
c3f885dfb4dd1f3cc0f44954fa866e3e7196d0e8fb6c7a9ce6ff712feda56b78
```

The compatibility certificate SHA-256 remains `fe937c685e7cd2c010af76a23c6ea4be0114b0e4146b62cc917dcd19b2d43205`. Its subject is Android Debug; the APK is an optimized Release build with debugging disabled. Receiver ports remain unauthenticated on the local network. See [TRUST.md](https://github.com/4789-app/4789-tv/blob/v0.2.7/4789TV/TRUST.md).

### Downloads and source code

[APK](https://github.com/4789-app/4789-tv/releases/download/v0.2.7/4789tv.apk) · [First-party source](https://github.com/4789-app/4789-tv/releases/download/v0.2.7/first-party-source.tar.gz) · [Native corresponding source](https://github.com/4789-app/4789-tv/releases/download/v0.2.7/native-corresponding-source.tar.gz) · [Provenance](https://github.com/4789-app/4789-tv/releases/download/v0.2.7/SOURCE_PROVENANCE.json) · [Checksums](https://github.com/4789-app/4789-tv/releases/download/v0.2.7/SHA256SUMS.txt) · [Report an issue](https://github.com/4789-app/4789-tv/issues)

## 0.2.6

October 29, 2026 · Downloader **5873252** · package `com.fourseveneightnine.tv` · version code 50.

### New and fixed

- **Collections → TorBox Library** loads every account page and sorts newest additions first. It works with the TV's saved TorBox key after the phone disconnects.
- Ready single-file items play their exact torrent/file directly. Multi-file or unclear episode packs show the actual provider filenames and IDs. Saved ambiguous sources never select the largest video automatically.
- Uncached releases show **Not ready**. Cache inspection does not add or acquire them. Add the release yourself, then refresh.
- File-specific history and Retry retain the same hash/file after restart or link expiry. A season-zero special no longer rejects the complete paired catalog.
- Moving focus through channels automatically changes the one live preview. OK expands it full screen. Repeated navigation cancels earlier loading work rather than queuing it.
- Highlighting an unlocked group selects it. Right enters a permanently composed channel-list target. The preview keeps groups, channels and video visible together. Locked groups still require unlocking.
- Stremio QR import uses its own modal window. Add & update, Replace and Cancel keep focus inside that window instead of Settings behind it.
- Matching orange/green **4789 TV** launcher icons, adaptive/round icon support, five legacy densities and 320×180 / 640×360 TV banners.
- Includes all saved TV work from this session: 0.2.5 exact Library/TamilMV sync and natural-ratio landscape geometry, 0.2.4 IPTV controls/preview, and earlier Favorites/Watchlist and browsing fixes.

### Update

Enter **5873252** in Downloader or open [4789library.com/tv](https://4789library.com/tv), then choose **Update**. Do not uninstall or clear storage. For prepared TamilMV/phone Library references, update the matching iPhone IPA too and open it on the same Wi-Fi. The native TorBox Library reads the account directly with the saved key.

### Verification and limits

Release build/lint and Android foundation checks passed: 704 TV unit tests per variant, 224 shared-data, 74 phone and 10 contract tests. APK version, compatibility certificate, non-debuggable status and 16 KiB alignment passed. All 12 native library entries match 0.2.5. The iPhone transfer/installer checks pass on the two iPhone destinations; the final IPA uses the repository's mandatory iCloud pipeline.

The user requested release for their own Onn 4K Pro test. No new Android simulator or physical TV focus, playback, launcher-mask, HDR or audio acceptance is claimed. TorBox readiness and network speed determine start time. The current landscape geometry is included; foreground overlap, bright-art readability and the wider flagship Markdown audit remain incomplete.

APK: 29,048,759 bytes. SHA-256: `d7d2a2043ecd3faeeb67b3fb6cd7b3fd7a1adecbb40e9033ab5db706e9c3e63e`.

[APK](https://github.com/4789-app/4789-tv/releases/download/v0.2.6/4789tv.apk) · [Source](https://github.com/4789-app/4789-tv/releases/download/v0.2.6/first-party-source.tar.gz) · [Checksums](https://github.com/4789-app/4789-tv/releases/download/v0.2.6/SHA256SUMS.txt)

## 0.2.5

October 29, 2026 · Downloader **5873252** · package `com.fourseveneightnine.tv` · version code 49.

### New and fixed

- Library Play keeps embedded addon video links and provider-owned file IDs. It does not replace them with an IMDb title-source search.
- The matching iPhone app syncs exact saved Library torrent/file IDs and prepared TamilMV sources during pairing and later trusted updates.
- Collections always exposes **TamilMV Collection**. Imported Library/TamilMV references remain available after phone disconnection and TV restart.
- Saved TorBox files open through their exact torrent/file IDs. An absent file or episode fails clearly instead of choosing another release or the largest file.
- Saved phone source choices survive metadata-only server refreshes. Catalog updates avoid rebuilding the TV's settings services.
- Home and Detail include the current landscape checkpoint: full-width artwork, actual image ratio, preserved top edge, device-pixel image sizing and a lighter side fade.
- Includes the earlier IPTV switching, hold/release, Back-to-guide, live preview, Favorites/Watchlist and browsing changes.

### Update

Enter **5873252** in Downloader, or open [4789library.com/tv](https://4789library.com/tv), and choose **Update**. Do not uninstall or clear storage. Update the matching iPhone app too; open it on the same Wi-Fi to sync the new source references. First setup uses **Send my setup to the TV** and TV approval.

### Verification and limits

Android build/lint and unit checks passed: 702 TV tests per variant, 220 shared-data, 74 phone and 10 contract tests. The optimized APK retains the compatibility certificate, is non-debuggable, and passed ZIP/16 KiB alignment. All 12 native library entries are byte-identical to 0.2.4. iPhone exact-source transfer unit tests passed on iPhone 17 Pro and Pro Max simulators (9 each).

The user explicitly requested release for their own Onn 4K Pro test. This release has no new TV simulator or physical-device playback acceptance. Exact start time depends on TorBox readiness and the network. Uncached or deleted files cannot start instantly. The user's original addon response has not been captured.

The saved landscape geometry is included, but text/poster overlap, bright-art readability, full 4K sharpness/device checks and the wider flagship audit remain incomplete. This is a user-test checkpoint, not a claim that every original Markdown item is complete.

APK: 28,128,999 bytes. SHA-256: `3d96e22c81ab1040236256f622aa513329df16f2a355ecf2bec9fd2e1b580ecf`.

[APK](https://github.com/4789-app/4789-tv/releases/download/v0.2.5/4789tv.apk) · [Source](https://github.com/4789-app/4789-tv/releases/download/v0.2.5/first-party-source.tar.gz) · [Checksums](https://github.com/4789-app/4789-tv/releases/download/v0.2.5/SHA256SUMS.txt)

## 0.2.4

Released October 29, 2026 · Android TV, Google TV and Android-based Fire TV

Switch live channels from the remote and browse with a small live video window.

### New

- In full-screen live video, Right selects Next Channel and Left selects Previous Channel. Dedicated Channel Up/Down also work. The raised player controls keep their normal directional navigation.
- Hold a channel key to move through names and numbers. Release to play the final selection. Numbers follow the selected list order.
- Select a channel to open its live preview beside the usable channel list. Choose **Watch full screen** to expand the same player.

### Improved

- Channel switching keeps the selected category and its order. Favorites, Recent and Search selections retain their displayed list order.
- Repeated selection cancels older lookup work. Held selection does not queue stream opens.
- Preview and full-screen playback share one video player and audio session. A second decoder or provider stream is no longer required for this preview.

### Fixed

- Back from full-screen live playback opens the current category list and restores the selected channel's row and scroll position.
- Preview loading and stream errors stay within the preview area. Other channels remain selectable.
- Search results keep input focus. Retry buttons retain remote control. Abandoned initial channel lookups cannot open over a later screen.

### Before and after

| Before | After |
| --- | --- |
| Right opened the guide. | Right/Left change the live channel. |
| Held steps could open repeated streams. | Names advance during the hold; release commits the final choice. |
| Back stopped playback. | First Back opens the current channel list. |
| Preview needed a second stream and decoder. | The existing live player appears in the small window. |

### Update without losing your setup

Open Downloader and enter **5873252**, or visit [4789library.com/tv](https://4789library.com/tv).
Choose **Update** over the installed app. Do not uninstall or clear storage.
The app ID, compatibility signing key, library schema and settings storage are unchanged.

### Verification and known limits

- Clean Android foundation plus final builds/lint passed. Each of three Debug TV variants and optimized Sideload Release passed700 unit tests; client data215, phone74 and contract10. No failures, errors or skipped tests.
- Source review checked category order, held-key release, stale-work guards, Back focus, error ownership and the single video viewport. Release-tool checks passed.
- **No simulator playback testing was run for Issue2, as requested.** Physical onn/Fire TV remote timing, live provider playback, focus, native SurfaceView resizing and audio integration remain unverified.
- Portal link authorization can finish before the preview opens. Provider and network limits still apply.
- Issue1 landscape-poster work and the wider flagship audit remain separate and incomplete. This release does not include unfinished Issue1 artwork changes.
- APK integrity,16KiB alignment, non-debuggable status and the established certificate passed. All12 native libraries match0.2.3; no new native rebuild or reproducible-build attestation is claimed.
- The compatibility build retains target API28 and the Android Debug certificate subject. Existing network and platform limits remain in [TRUST.md](4789TV/TRUST.md).

### Downloads and source

- [APK](https://github.com/4789-app/4789-tv/releases/download/v0.2.4/4789tv.apk)
- [First-party source](https://github.com/4789-app/4789-tv/releases/download/v0.2.4/first-party-source.tar.gz)
- [Native corresponding source](https://github.com/4789-app/4789-tv/releases/download/v0.2.4/native-corresponding-source.tar.gz)
- [Source provenance](https://github.com/4789-app/4789-tv/releases/download/v0.2.4/SOURCE_PROVENANCE.json)
- [Checksums](https://github.com/4789-app/4789-tv/releases/download/v0.2.4/SHA256SUMS.txt)

Package: `com.fourseveneightnine.tv` · Version code: `48` · 28,096,227bytes
SHA-256: `2cd6ce4cbdf048aa1dd82b20cb3c0c5d7232750d23ffe98a9a63528b5b6a928b`

## 0.2.3

Released October 29, 2026 · Android TV, Google TV and Android-based Fire TV

Save titles from the remote, keep full cover images, and keep your place while browsing.

### New

- Hold the centre Select button on a Home, Discover or Search poster. Choose Favorites or Watchlist, then press Select to add or remove it. Changes save at once.
- Nonempty Favorites and Watchlist lists appear as poster rows on Home. See all opens the complete list.
- Discover's Catalog panel includes local Favorites and Watchlist choices for Movies, Series and Anime.

### Improved

- Home rows move with a short animation. Returning to a row keeps the previous poster and horizontal position.
- A later remote move replaces an older scroll. Opening the menu cancels a pending move. Reduced Motion keeps direct movement.
- Backgrounds use one bounded image request. The delayed original-size replacement and unnecessary list copying were removed.
- The guide applies saved visibility and group-order rules. Source form fields support Up and Down after the keyboard closes.

### Fixed

- Portrait and landscape artwork fit their image areas. Full source images retain their top and bottom; space may remain beside a portrait in a wide area.
- Save panels receive focus and return to the originating poster. Empty saved lists offer a recovery action.
- Returning from Home See all restores its original control, even if a saved row changed above it.
- Pending row moves use stable row identity when empty rows disappear.
- Global Search retains entered text when returning from Detail.

### Before and after

| Before | After |
| --- | --- |
| The save checklist did not offer system Favorites or Watchlist. | Both lists are reachable from the remote and appear on Home and in Catalog. |
| Some wide image areas cut off cover artwork. | The complete image fits, with margins where needed. |
| Row moves snapped and reset to the first poster. | Moves animate and keep the selected poster. |

### Update without losing your setup

1. Open Downloader and enter **5873252**, or visit [4789library.com/tv](https://4789library.com/tv).
2. Open the APK and choose **Update** over the installed app.
3. Do not uninstall 4789 TV or clear its storage.

The app ID, compatibility signing key, library schema and encrypted settings storage are retained.
Favorites and Watchlist are TV-local and separate for each profile. This update does not add phone synchronization for these lists.

### Verification and known limits

- The full clean Android foundation gate passed. Each of three Debug TV variants and Sideload Release passed 698 tests. Client data passed 215 tests; phone passed 74; contract passed 10. There were no failures, errors or skipped tests.
- The exact release APK updated the Google TV Android 14 ARM64 emulator in place. Its installed hash matched; receiver identity and saved Watchlist were retained. Held Select, saving and return focus passed on those bytes.
- Generated edge-marker images verified full covers on Home, Discover, collections, Detail and IPTV movie/series lists. All active client image paths were checked for explicit cropping.
- Generated H.264/AAC playback, pause/resume, seek, audio selection, external subtitle on/off and stop/reopen passed on the exact APK.
- The APK is optimized and non-debuggable. ZIP integrity, 16 KiB alignment and the established certificate passed. All 12 native library entries match 0.2.2; the matching native source archive is retained.
- The wider flagship Markdown audit remains in progress. Physical onn 4K Pro smoothness, overscan, hardware codecs, HDR/audio routes, providers and full accessibility remain on-device checks.
- The compatibility build retains target API 28 and the Android Debug certificate subject. Installation can show an older-Android warning. Keep Play Protect enabled; see [INSTALL.md](INSTALL.md) and [TRUST.md](TRUST.md).
- Local-network receiver control ports remain unauthenticated. Stalker catch-up remains unsupported. Recording, preview and Multiview depend on the provider and device.
- No new native rebuild or byte-for-byte reproducible-build attestation is claimed.

### Downloads and source

- [APK](https://github.com/4789-app/4789-tv/releases/download/v0.2.3/4789tv.apk)
- [First-party source](https://github.com/4789-app/4789-tv/releases/download/v0.2.3/first-party-source.tar.gz)
- [Native corresponding source](https://github.com/4789-app/4789-tv/releases/download/v0.2.3/native-corresponding-source.tar.gz)
- [Source provenance](https://github.com/4789-app/4789-tv/releases/download/v0.2.3/SOURCE_PROVENANCE.json)
- [Checksums](https://github.com/4789-app/4789-tv/releases/download/v0.2.3/SHA256SUMS.txt)

Package: `com.fourseveneightnine.tv` · Version code: `47`


## 0.2.2

Released October 28, 2026 · Android TV, Google TV and Android-based Fire TV

Find catalogs faster and keep changing channels while a stream connects. This release includes the complete current TV application and the earlier 0.2.1 features.

### New

- Search the Catalog panel by catalog or add-on name. Your query stays when you choose a result and return.
- Groups and Channels stay beside each other in the Channels screen.

### Improved

- Down from the Channels header or tab row enters the left Groups pane. Right enters Channels; Left returns to Groups.
- A selected group has a checkmark. Remote focus remains a separate visible state.
- Channel buttons accept repeated presses while a stream loads. A later choice cancels the older tuning job.
- Holding a channel button continues moving at a controlled rate. Playback settles on the last selected channel.

### Fixed

- Loading no longer blocks later channel choices or lets an older loading job clear the new state.
- Loading artwork follows the current channel.
- Approved settings imports enable browsing without restarting the app.
- An empty catalog query can enter the catalog list with Down. A query with no matches offers a reachable Clear search action.

### Update without losing your setup

1. Open Downloader and enter **5873252**, or visit [4789library.com/tv](https://4789library.com/tv).
2. Open the APK and choose **Update** over the installed app.
3. Do not uninstall 4789 TV or clear its storage.

The package ID and compatibility signing certificate are retained. No library database or settings schema was changed by these fixes.

### Verification and known limits

- The clean Android foundation gate passed. Each of the three debug TV variants and the optimized Sideload Release variant passed 689 tests. The contract passed 10 tests, phone passed 74 tests, and shared client data passed 214 tests.
- An in-place emulator update from the public 0.2.1 APK preserved the receiver identity and saved app state. Installed APK bytes matched the release file. Playback, pause/resume, seeking, audio selection, external subtitle on/off, and stop/reopen passed with generated test media.
- APK alignment, ZIP integrity and the established signing certificate were verified. All 12 native library entries are byte-identical to 0.2.1. The release build is optimized and is not debuggable.

- Catalog search, clearing, query return, Groups/Channels focus, delayed channel loading, and held input were tested in the official Google TV Android 14 ARM64 emulator.
- A 1,000-episode fixture verified existing latest/oldest sorting, held scrolling, playback and return to the same row. Episode sorting was already present in 0.2.1.
- The full flagship experience is not complete. The TV audit records 21 passes and 81 unchecked items. A physical onn 4K Pro remote, hardware codecs, HDR/audio routes, live provider compatibility, accessibility, and the remaining guide flows still need checks.
- The compatibility APK retains target API 28. Google TV can show an older-Android-version warning during installation; see the [install guide](https://github.com/4789-app/4789-tv/blob/main/4789TV/INSTALL.md). Play Protect does not need to be disabled.
- Stalker catch-up remains unsupported. Recording, catch-up, preview and Multiview depend on the provider and device.
- The compatibility certificate still has the Android Debug subject. Local-network control ports remain unauthenticated. Use a trusted home network; read [TRUST.md](https://github.com/4789-app/4789-tv/blob/main/4789TV/TRUST.md).
- Native source archives and source-to-binary mapping accompany the release. No new native rebuild or byte-for-byte reproducible-build attestation is claimed.

### Downloads and source

- [APK](https://github.com/4789-app/4789-tv/releases/download/v0.2.2/4789tv.apk)
- [First-party source](https://github.com/4789-app/4789-tv/releases/download/v0.2.2/first-party-source.tar.gz)
- [Native corresponding source](https://github.com/4789-app/4789-tv/releases/download/v0.2.2/native-corresponding-source.tar.gz)
- [Source provenance](https://github.com/4789-app/4789-tv/releases/download/v0.2.2/SOURCE_PROVENANCE.json)
- [Checksums](https://github.com/4789-app/4789-tv/releases/download/v0.2.2/SHA256SUMS.txt)

Package: `com.fourseveneightnine.tv` · Version code: `46`


## 0.2.1

Released October 6, 2026 · Android TV, Google TV, NVIDIA Shield and Android-based Fire TV

This update improves TV browsing, the player and standalone IPTV. Your TV can keep its own
IPTV accounts and library without a connected phone.

### New

- **Live TV guide:** browse channels, categories, Favorites, Recents and Search over the playing video. Use Last channel to return to the previous channel.
- **Broader search:** results separate live channels, programmes, movies, series and categories.
- **Episode sorting:** choose Latest episode, Latest air date or Oldest episode. Long M3U series can include more than 2,000 episodes.
- **Stalker support:** browse movies, series, seasons and episodes, with native programme information and refreshed playback links.
- **Player options:** audio, subtitles, subtitle fonts, picture fit, restart and source information. Preview, Multiview, recording and catch-up depend on provider and device support.

### Improved

- **TV layout:** larger posters, clearer focus, wrapped source names and descriptions, and a consistent Home, Detail and Sources style.
- **Saved artwork and catalogs:** poster caching, prefetch and encrypted TV-local catalogs reduce repeated loading.
- **Category ordering:** saved priorities put Telugu, cricket and sports before Hindi, Tamil and English groups. Mixed and dubbed content can still need review.

### Fixed

- Retry refreshes IPTV movie and episode links and carries the saved playback position.
- Held seeking uses timed steps. Returning from an episode no longer resets its list position.
- Cache Clear prevents an older request from writing its result back into the cleared cache.
- A failed early refresh no longer replaces the full saved library with its startup preview.
- On-demand categories are saved to disk. Multiview cannot offer an extra slot beyond the stream limit.
- Back stops playback and returns to the previous screen. The opening button release no longer accidentally pauses playback.

### Update without losing your setup

1. Open Downloader and enter **5873252**, or visit [4789library.com/tv](https://4789library.com/tv).
2. Open the APK and choose **Update** over the installed app.
3. **Do not uninstall 4789 TV or clear its storage.**

This release keeps the existing app ID and signing key. The library database schema and encrypted
settings storage are unchanged. This supports an in-place update that retains your settings,
accounts, Favorites and watch history. If Android reports a signature mismatch, stop and contact
[support](https://github.com/4789-app/4789-tv/issues); do not uninstall to force the update.

### Known limitations

- This release passed offline tests and package checks. A physical TV upgrade, remote, layout and sustained playback test was not available.
- Stalker catch-up is not supported. Recording, catch-up, muted preview and Multiview are available only when their requirements are met.
- Category labels do not verify every title's original language. Dolby Vision, Dolby Atmos and HDR10+ brand artwork remains incomplete.
- Text clarity and smoothness on every screen still need TV measurements. No new instant-playback or frame-rate claim is made.

### Verification and security

- 687 tests passed in each TV Debug variant and the Sideload Release suite; 214 data tests passed.
- The optimized, non-debuggable Release APK passed the clean Android build, signature, APK integrity and 16 KiB alignment checks.
- The APK secret scan found no matches. Five source-scan flags were verified as synthetic test values.
- Dependency and native advisory checks found no confirmed reachable issue in the checked candidate set. This is not a guarantee against every vulnerability.
- The compatibility signing certificate still has the Android Debug subject. The app's local-network control ports are unauthenticated, and HTTP IPTV sources use their configured transport. Use a trusted home network; see [trust and security details](https://github.com/4789-app/4789-tv/blob/main/4789TV/TRUST.md).

### Downloads and source code

- [APK](https://github.com/4789-app/4789-tv/releases/download/v0.2.1/4789tv.apk)
- [First-party source](https://github.com/4789-app/4789-tv/releases/download/v0.2.1/first-party-source.tar.gz)
- [Native source package](https://github.com/4789-app/4789-tv/releases/download/v0.2.1/native-corresponding-source.tar.gz)
- [Source provenance](https://github.com/4789-app/4789-tv/releases/download/v0.2.1/SOURCE_PROVENANCE.json)
- [Checksums](https://github.com/4789-app/4789-tv/releases/download/v0.2.1/SHA256SUMS.txt)

Package: `com.fourseveneightnine.tv` · Version code: `45` · APK: `28,047,079 bytes`

SHA-256:

```text
3d3ee2b28d110d808f300155b2a745f4b27c12a3402eb13e08000c4b99a91597
```

These notes are the maintained, user-facing summary. The original release receipt remains in the
published assets. The APK, source tag and checksummed release files have not been replaced.


## 0.2.0 — September 24, 2026

### New

- A full TV client with Search, Home, Discover, Collections, Calendar and Settings.
- Detail, Sources and Player screens open from a selected title. Phone casting remains available.

### Improved

- Filled navigation icons and tighter left-rail spacing.
- Selected poster titles appear below the focus ring.

### Update without losing your setup

Use the matching signing key and install over the existing app. Do not uninstall or clear storage.
This is a previous release; Downloader code 5873252 serves the latest release listed above.

[0.2.0 release](https://github.com/4789-app/4789-tv/releases/tag/v0.2.0)

## Earlier releases

See the original release records for their changes and verification limits:

- [0.1.42](https://github.com/4789-app/4789-tv/releases/tag/v0.1.42)
- [0.1.41](https://github.com/4789-app/4789-tv/releases/tag/v0.1.41)
- [0.1.34](https://github.com/4789-app/4789-tv/releases/tag/v0.1.34)
