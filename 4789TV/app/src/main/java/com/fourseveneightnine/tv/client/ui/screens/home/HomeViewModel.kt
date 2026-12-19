package com.fourseveneightnine.tv.client.ui.screens.home

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fourseveneightnine.tv.catalog.TVLetterboxdClient
import com.fourseveneightnine.tv.catalog.TVLetterboxdIdentity
import com.fourseveneightnine.tv.client.ClientGraph
import com.fourseveneightnine.tv.client.data.addons.Addon
import com.fourseveneightnine.tv.client.data.addons.AddonCatalog
import com.fourseveneightnine.tv.client.data.addons.CatalogExtra
import com.fourseveneightnine.tv.client.data.catalog.CatalogItem
import com.fourseveneightnine.tv.client.data.catalog.Shelf
import com.fourseveneightnine.tv.client.data.catalog.ShelfKind
import com.fourseveneightnine.tv.client.data.catalog.SnapshotSource
import com.fourseveneightnine.tv.client.data.catalog.SnapshotState
import com.fourseveneightnine.tv.client.data.library.CollectionSummary
import com.fourseveneightnine.tv.client.data.library.CollectionDetail
import com.fourseveneightnine.tv.client.data.library.ContinueItem
import com.fourseveneightnine.tv.client.data.library.LibraryRepository
import com.fourseveneightnine.tv.client.data.meta.displayTitleOrNull
import com.fourseveneightnine.tv.client.data.meta.Meta
import com.fourseveneightnine.tv.client.data.refresh.Freshness
import com.fourseveneightnine.tv.startup.ReceiverDiagnostics
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.sync.withLock

// ------------------------------------------------------------------ UI models

/**
 * One browse card. Immutable and flat on purpose: the hero reads six fields off whatever card the
 * ring sits on, and a row of forty of these is compared on every recomposition.
 */
@Immutable
internal data class HomeCard(
    val id: String,
    val type: String,
    val title: String,
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val logoUrl: String? = null,
    val year: Int? = null,
    val runtimeMinutes: Int? = null,
    val genre: String? = null,
    val rating: Double? = null,
    val overview: String? = null,
    val isNew: Boolean = false,
    val posterLookupId: String? = null,
    val tmdbID: Int? = null,
    val genres: List<String> = emptyList(),
    val originalLanguage: String? = null,
    val countries: List<String> = emptyList(),
    val castNames: List<String> = emptyList(),
    val directors: List<String> = emptyList(),
    val studios: List<String> = emptyList(),
    val keywords: List<String> = emptyList(),
    val spokenLanguages: List<String> = emptyList(),
    val releaseStatus: String? = null,
    val releaseDate: String? = null,
    val tmdbVotes: Int? = null,
    val popularity: Double? = null,
    val certification: String? = null,
    val imdbRating: Double? = null,
    val tmdbRating: Double? = null,
    val hasTrailer: Boolean = false,
    val imdbID: String? = null,
    val collectionIds: Set<Long> = emptySet(),
    val hasPlaybackHistory: Boolean = false,
    val continuing: Boolean = false,
    val finishedMovie: Boolean = false,
    val metadataLookupAllowed: Boolean = true,
    val letterboxdIdentity: TVLetterboxdIdentity? = null,
    val posterFallbackUrl: String? = null,
    val collectionFocusKey: String? = null,
) {
    val key: String get() = collectionFocusKey ?: "$type:$id"
    val catalogMediaType: String? get() =
        letterboxdIdentity?.type ?: type.takeUnless { id.startsWith(TVLetterboxdClient.FILM_ID_PREFIX) }
    val needsDisplayMetadata: Boolean get() = displayTitleOrNull(title, id) == null || posterUrl.isNullOrBlank()
}

/** One Continue Watching card. The line is built once, here, not in the row. */
@Immutable
internal data class HomeContinueCard(
    val card: HomeCard,
    val line: String,
    val progress: Float,
    val season: Int?,
    val episode: Int?,
    val resumeFromMs: Long,
    val stillUrl: String?,
    val pendingNextEpisode: Boolean = false,
)

/** One folder card on the Home collections row. */
@Immutable
internal data class HomeFolderCard(
    val id: Long,
    val name: String,
    val count: Int,
    val accent: String,
    val previewPosters: List<String>,
)

/** Which catalog a "See all" card opens as a full grid. */
@Immutable
internal data class HomeCatalogRef(
    val manifestUrl: String,
    val type: String,
    val catalogId: String,
    val name: String,
    val requiredGenre: String? = null,
)

/** The one active See all catalog. Pages survive Detail without retaining Compose UI objects. */
@Immutable
internal data class HomeCatalogState(
    val catalog: HomeCatalogRef,
    val items: List<HomeCard> = emptyList(),
    val loading: Boolean = true,
    val exhausted: Boolean = false,
    val failed: Boolean = false,
    val nextSkip: Int = 0,
)

/** One row on Home. Every row carries its own stable key, so an insert never moves another row. */
@Immutable
internal sealed interface HomeRow {
    val key: String
    val title: String

    @Immutable
    data class AllCatalogs(val available: Boolean) : HomeRow {
        override val key: String get() = "row:all-catalogs"
        override val title: String get() = "All catalogs"
    }

    @Immutable
    data class Continue(val items: List<HomeContinueCard>) : HomeRow {
        override val key: String get() = KEY
        override val title: String get() = "Continue watching"

        companion object { const val KEY = "row:continue" }
    }

    @Immutable
    data class Collections(val items: List<HomeFolderCard>) : HomeRow {
        override val key: String get() = KEY
        override val title: String get() = "Your collections"

        companion object { const val KEY = "row:collections" }
    }

    /**
     * An add-on catalog or a snapshot shelf. [items] is empty while it is still loading.
     *
     * [removed] marks a row that answered empty or failed. It is not dropped from the list here:
     * dropping it under the ring pulls every row below it up one block, which is the band jumping
     * (spec §3.7). [HomePlan.visibleRows] decides when it may go.
     */
    @Immutable
    data class Posters(
        override val key: String,
        override val title: String,
        val items: List<HomeCard>,
        val staleLabel: String? = null,
        val loading: Boolean = false,
        val catalog: HomeCatalogRef? = null,
        val removed: Boolean = false,
        val savedCollectionId: Long? = null,
    ) : HomeRow
}

/** Everything the screen draws. */
@Immutable
internal data class HomeState(
    val rows: List<HomeRow> = emptyList(),
    val settingsLoaded: Boolean = false,
    val loading: Boolean = true,
    val failed: Boolean = false,
    val libraryReady: Boolean = false,
) {
    /** A row that can take focus has items. A skeleton never does (plan §7.4 rule 4). */
    val focusableRows: List<HomeRow> get() = rows.filter { it.itemCount > 0 }

    val hasContent: Boolean get() = rows.any { it !is HomeRow.AllCatalogs && it.itemCount > 0 }
}

internal val HomeRow.itemCount: Int
    get() = when (this) {
        is HomeRow.Continue -> items.size
        is HomeRow.Collections -> items.size
        is HomeRow.Posters -> items.size
        is HomeRow.AllCatalogs -> if (available) 1 else 0
    }

// ------------------------------------------------------------------ pure logic

/**
 * The row-order and label rules, kept free of Compose and of Android so they can be tested on a
 * plain JVM. Everything the view model decides that is not "call this repository" lives here.
 */
internal object HomePlan {

    /**
     * Row order for a television: Continue, add-on catalogs, non-empty pinned collections, then
     * snapshot shelves. A collection with no titles is useful in the editor, not as the first giant
     * card on Home.
     *
     * Continue and collections keep their slots from the first publish even while they are empty.
     * Both come from Room flows that emit after the catalogs have painted, and inserting either at
     * index 0 later moved every row below it down 291 or 326 px (F04). An empty one holds its key,
     * takes no height and cannot be focused, so it is still "removed, not drawn empty"
     * (spec §3.9.9).
     */
    fun rows(
        continueItems: List<HomeContinueCard>,
        folders: List<HomeFolderCard>,
        catalogRows: List<HomeRow.Posters>,
        shelfRows: List<HomeRow.Posters>,
        savedRows: List<HomeRow.Posters> = emptyList(),
    ): List<HomeRow> = buildList {
        add(HomeRow.Continue(continueItems))
        addAll(savedRows)
        add(HomeRow.AllCatalogs(catalogRows.isNotEmpty() || savedRows.isNotEmpty()))
        addAll(catalogRows)
        add(HomeRow.Collections(folders.filter { it.count > 0 }))
        // A signed snapshot can mirror a live add-on catalog. Drawing both produced consecutive
        // shelves with the exact same heading and made Home look duplicated. Prefer the live row
        // while it is healthy; if it later fails/empties, the snapshot is allowed back in.
        val liveTitles = catalogRows
            .asSequence()
            .filterNot(HomeRow.Posters::removed)
            .map { it.title.trim().lowercase() }
            .toSet()
        addAll(shelfRows.filter { shelf ->
            val shelfTitle = shelf.title.trim().lowercase()
            liveTitles.none { liveTitle ->
                liveTitle == shelfTitle || liveTitle.startsWith("$shelfTitle · ")
            }
        })
    }

    fun savedRows(collections: List<CollectionDetail>): List<HomeRow.Posters> =
        collections.filter { it.items.isNotEmpty() }.map { collection ->
            HomeRow.Posters(key = "saved:${collection.sourceRef}", title = collection.name,
                items = collection.items.take(24).map { item ->
                    HomeCard(item.canonicalId, item.mediaType, item.title, posterUrl = item.posterUrl)
                }, savedCollectionId = collection.id)
        }

    /** The first playable card seeds the stable hero before Compose places initial focus. */
    fun featuredCard(rows: List<HomeRow>): HomeCard? = rows.firstNotNullOfOrNull { row ->
        when (row) {
            is HomeRow.Continue -> row.items.firstOrNull()?.card
            is HomeRow.Posters -> row.items.firstOrNull()
            is HomeRow.Collections -> null
            is HomeRow.AllCatalogs -> null
        }
    }

    /**
     * The rows the band draws.
     *
     * Spec §3.7: "A row that answers empty is removed. If focus is inside or below that row, the
     * removal waits until focus moves above it." [focusedKey] is the row the ring sits on. A
     * removed row at or above it keeps its place and its height; only rows below the ring go, and
     * `Modifier.animateItem` slides the rest up rather than cutting (spec §3.6).
     *
     * With nothing focused there is no ring to protect, so every removed row goes at once.
     */
    fun visibleRows(rows: List<HomeRow>, focusedKey: String?): List<HomeRow> {
        if (rows.none { it is HomeRow.Posters && it.removed }) return rows
        val focused = rows.indexOfFirst { it.key == focusedKey }
        return rows.filterIndexed { index, row ->
            row !is HomeRow.Posters || !row.removed || index <= focused
        }
    }

    /**
     * Which row the rail's RIGHT and the shell's rescue net put the ring back on.
     *
     * Never row 1 when a lower row had it. Asking the column itself scrolls the band to its head,
     * and that snap is the second half of the movement the owner sees (F03). [lastFocusedRow] is
     * -1 until a card has been focused, and row 1 is the right answer then. A row index left over
     * from a longer list is clamped rather than thrown away, so the band still lands near where
     * the viewer was.
     */
    fun restoreRow(lastFocusedRow: Int, rowCount: Int): Int {
        if (rowCount <= 0) return 0
        return lastFocusedRow.coerceIn(0, rowCount - 1)
    }

    /** Resolve a pending move by identity after empty or saved rows change the layout. */
    fun verticalTarget(rows: List<HomeRow>, from: Int, pendingKey: String?, direction: Int): Int? {
        if (rows.isEmpty()) return null
        val pending = rows.indexOfFirst { it.key == pendingKey }
        val origin = if (pending >= 0) pending else from.coerceIn(rows.indices)
        val candidates = if (direction < 0) (origin - 1 downTo 0) else (origin + 1 until rows.size)
        return candidates.firstOrNull { (rows.getOrNull(it)?.itemCount ?: 0) > 0 }
    }

    /**
     * Spec §3.7 Error: every source answered and none of them produced a row.
     *
     * "No add-ons at all" is the empty state, not this one, so a box that planned no catalog rows
     * never reads as failed.
     */
    fun failed(settled: Boolean, catalogRows: List<HomeRow.Posters>, rows: List<HomeRow>): Boolean =
        settled &&
            catalogRows.isNotEmpty() &&
            catalogRows.none { it.loading } &&
            rows.none { it !is HomeRow.AllCatalogs && it.itemCount > 0 }

    /** The stable key a catalog row keeps for the whole session. */
    fun catalogKey(manifestUrl: String, catalog: AddonCatalog): String = "catalog:" + catalog.uid(manifestUrl)

    /** How many catalog rows Home draws when the phone stated no order of its own. */
    const val CATALOG_ROW_CAP: Int = 12

    /**
     * The add-on catalog rows, in `catalogOrder`, as skeletons until each one answers.
     *
     * `AddonRegistry.catalogs()` returns every catalog every add-on declares and sorts it; it does
     * not choose. On the owner's box that is 342 catalogs, which is 342 network calls and 342 rows
     * on a screen a viewer walks with a D-pad. So `catalogOrder` is read as a choice as well as an
     * order: when the phone stated one, Home draws exactly those catalogs. With no stated order the
     * registry's first [CATALOG_ROW_CAP] stand in, which is a home screen rather than a directory.
     */
    fun catalogSkeletons(
        catalogs: List<Pair<Addon, AddonCatalog>>,
        catalogOrder: List<String> = emptyList(),
        cap: Int = CATALOG_ROW_CAP,
    ): List<HomeRow.Posters> {
        val seen = mutableSetOf<String>()
        val unique = catalogs.filter { (addon, catalog) ->
            catalog.canBrowse && seen.add(catalogKey(addon.manifestURL, catalog))
        }
        // A phone order is a preference, never a whitelist. Older phone exports use a different
        // UID scheme, so filtering by it hid every unmatched catalog from Home.
        val rank = catalogOrder.withIndex().associate { (index, uid) -> uid to index }
        val chosen = unique.sortedBy { (addon, catalog) ->
            rank[catalog.uid(addon.manifestURL)] ?: rank[catalog.id] ?: Int.MAX_VALUE
        }.take(cap)
        // Two add-ons both declare a catalog called "New", and Home drew two headers reading "New"
        // one above the other (F29). A name only one add-on uses is left alone.
        val names = chosen.map { (addon, catalog) -> catalog.name.ifBlank { addon.displayName } }
        val shared = names.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        // Try the type first: Cinemeta's two "Popular" rows read "Popular movies" and "Popular
        // series", not "Popular · Cinemeta · Movie". The add-on name only comes in when two
        // add-ons still collide after that.
        val typed = chosen.mapIndexed { index, (_, catalog) ->
            val base = names[index]
            if (base in shared) "$base ${typeWord(catalog.type)}" else base
        }
        val sharedTyped = typed.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        return chosen.mapIndexed { index, pair ->
            val (addon, catalog) = pair
            val base = names[index]
            val name = if (typed[index] in sharedTyped && base != addon.displayName) {
                "$base · ${addon.displayName}"
            } else {
                typed[index]
            }
            HomeRow.Posters(
                key = catalogKey(addon.manifestURL, catalog),
                title = name,
                items = emptyList(),
                loading = true,
                catalog = HomeCatalogRef(addon.manifestURL, catalog.type, catalog.id, name, catalog.requiredBrowseGenre),
            )
        }
    }

    private fun typeWord(type: String): String = when (type.lowercase()) {
        "movie" -> "movies"
        "tv", "channel" -> "channels"
        else -> type.lowercase()
    }

    /**
     * Fills one row's items in place.
     *
     * Order never changes: the row keeps the slot its key was given when the plan was made, which
     * is what "rows insert without moving focus" means in practice. A row that answered empty is
     * marked [HomeRow.Posters.removed] rather than dropped, because dropping it here moved every
     * row below it (F02). [visibleRows] drops it once the ring is above it.
     */
    fun applyResult(rows: List<HomeRow.Posters>, key: String, items: List<HomeCard>): List<HomeRow.Posters> =
        rows.map { row ->
            when {
                row.key != key -> row
                items.isEmpty() -> row.copy(items = emptyList(), loading = false, removed = true)
                else -> row.copy(items = items.distinctBy(HomeCard::key), loading = false, removed = false)
            }
        }

    /** Marks a row that failed. A failure leaves nothing behind, so it reads like an empty answer. */
    fun applyFailure(rows: List<HomeRow.Posters>, key: String): List<HomeRow.Posters> =
        rows.map { row ->
            when {
                row.key != key -> row
                row.items.isEmpty() -> row.copy(loading = false, removed = true)
                else -> row.copy(loading = false)
            }
        }

    /** Which signed snapshot a shelf came from. Drives the "hide the label while loading" rule. */
    /** Letterboxd rows on Home; the rest live in Collections. */
    const val MAX_LETTERBOXD_ROWS = 6

    fun sourceOf(kind: ShelfKind): SnapshotSource = when (kind) {
        ShelfKind.TMDB_MOVIES, ShelfKind.TMDB_SERIES -> SnapshotSource.PUBLIC_TMDB
        else -> SnapshotSource.PRIVATE_CATALOG
    }

    /**
     * "S2 E4 · 22 min left", spec §3.3.
     *
     * A row with an unknown duration keeps its place and says only what it knows; inventing
     * "0 min left" from a missing number is worse than saying nothing.
     */
    fun continueLine(item: ContinueItem): String {
        val parts = buildList {
            if (item.pendingNextEpisode) add("Up next")
            if (item.season != null && item.episode != null) add("S${item.season} E${item.episode}")
            else if (item.episode != null) add("E${item.episode}")
            remainingText(item.remainingMs, item.durationMs)?.let { add(it) }
        }
        return parts.joinToString(" · ")
    }

    /** The remaining-time half of the line, or null when the duration is unknown. */
    fun remainingText(remainingMs: Long, durationMs: Long): String? {
        if (durationMs <= 0L) return null
        val minutes = (remainingMs + 59_999L) / 60_000L
        return when {
            minutes <= 0L -> "finished"
            minutes < 60L -> "$minutes min left"
            else -> {
                val hours = minutes / 60
                val rest = minutes % 60
                if (rest == 0L) "${hours}h left" else "${hours}h ${rest}m left"
            }
        }
    }

    /** The hero button's label, spec §3.3. The button always says what it will do. */
    fun heroAction(card: HomeCard?, continueCard: HomeContinueCard?): String = when {
        card == null -> "Play"
        continueCard != null && continueCard.season != null && continueCard.episode != null ->
            (if (continueCard.resumeFromMs > 0) "Resume" else "Play") + " S${continueCard.season} E${continueCard.episode}"
        continueCard != null -> "Resume " + watchedText(continueCard.resumeFromMs) + " in"
        card.type.equals("series", ignoreCase = true) -> "Play"
        else -> "Play"
    }

    /** "1h 12m", for the resume label. */
    fun watchedText(positionMs: Long): String {
        val minutes = positionMs / 60_000L
        val hours = minutes / 60
        val rest = minutes % 60
        return if (hours > 0) "${hours}h ${rest}m" else "${rest}m"
    }

    /**
     * The hero meta line: `2024 · 2h 09m · Thriller · IMDb 7.8`.
     *
     * A missing field drops itself and its separator (spec §3.8). With nothing left the line hides,
     * which is this returning an empty string.
     */
    fun metaLine(card: HomeCard?): String {
        if (card == null) return ""
        return buildList {
            card.year?.let { add(it.toString()) }
            card.runtimeMinutes?.takeIf { it > 0 }?.let { add(runtimeText(it)) }
            card.genre?.takeIf { it.isNotBlank() }?.let { add(it) }
        }.joinToString(" · ")
    }

    fun runtimeText(minutes: Int): String {
        val hours = minutes / 60
        val rest = minutes % 60
        return if (hours > 0) "${hours}h ${rest.toString().padStart(2, '0')}m" else "${rest}m"
    }

    private fun trimZero(value: Double): String {
        val rounded = Math.round(value * 10.0) / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
    }

    /** Added in the last 48 hours: the one badge a Home poster may carry (spec §3.3). */
    const val NEW_WINDOW_MILLIS: Long = 48L * 60 * 60 * 1000
}

// ------------------------------------------------------------------ mapping

private val imdbPosterId = Regex("tt[0-9]{5,16}")
private val tmdbPosterId = Regex("tmdb:(?:(?:movie|series|tv):)?[1-9][0-9]{0,9}")

internal fun CatalogItem.toHomeCard(
    recoverPoster: Boolean = false,
    preserveIdentity: Boolean = false,
): HomeCard = HomeCard(
    // Saved provider identity must survive even when IMDb metadata is available.
    id = if (preserveIdentity || canonicalId.startsWith("saved:") || canonicalId.startsWith("saved-torbox:") || playbackSources.isNotEmpty()) canonicalId
        else imdbId?.takeIf { it.startsWith("tt") } ?: canonicalId,
    type = mediaType,
    title = title,
    posterUrl = posterUrl,
    backdropUrl = backdropUrl,
    year = metadataYear ?: year,
    genre = genres.firstOrNull(),
    genres = genres,
    overview = overview,
    tmdbID = tmdbId.takeIf { recoverPoster },
    posterLookupId = if (recoverPoster) {
        imdbId?.takeIf(imdbPosterId::matches)
            ?: canonicalId.substringAfterLast("::").takeIf { imdbPosterId.matches(it) || tmdbPosterId.matches(it) }
            ?: tmdbId?.takeIf { it > 0 }?.let { "tmdb:$it" }
    } else null,
)

internal fun com.fourseveneightnine.contract.DiscoverItem.toHomeCard(): HomeCard = HomeCard(
    id = id,
    type = type,
    title = title,
    posterUrl = posterURL,
    backdropUrl = backdropURL,
    year = year,
    rating = rating,
    genre = genres.firstOrNull(),
    genres = genres,
    overview = description,
)

internal fun ContinueItem.toHomeContinueCard(): HomeContinueCard = HomeContinueCard(
    card = HomeCard(
        id = canonicalId,
        type = mediaType,
        title = title,
        posterUrl = posterUrl,
        posterLookupId = canonicalId,
        backdropUrl = backdropUrl,
        overview = null,
    ),
    line = HomePlan.continueLine(this),
    progress = progressFraction,
    season = season,
    episode = episode,
    resumeFromMs = positionMs,
    stillUrl = backdropUrl ?: posterUrl,
    pendingNextEpisode = pendingNextEpisode,
)

internal fun CollectionSummary.toHomeFolderCard(): HomeFolderCard =
    HomeFolderCard(id = id, name = name, count = count, accent = accent, previewPosters = previewPosters)

// ------------------------------------------------------------------ view model

/** Home's navigation entry retains loaded rows while Detail is above it. */
internal class HomeViewModel(
    private val client: ClientGraph,
    private val now: () -> Long = System::currentTimeMillis,
) : ViewModel() {
    private val scope get() = viewModelScope

    // Memory only: catalog keys can contain credentialed manifest URLs.
    var appliedHomeEntry: Int = 0
    var detailReturnRowKey: String? = null
    var detailReturnCardKey: String? = null
    // Data only: keep the visible hero with this navigation entry while Detail is above Home.
    val focusedHeroCard = mutableStateOf<HomeCard?>(null)
    val focusedHeroContinue = mutableStateOf<HomeContinueCard?>(null)
    val settledHeroCard = mutableStateOf<HomeCard?>(null)
    var catalogOriginRowKey: String? = null
        private set
    private val mutableCatalog = MutableStateFlow<HomeCatalogState?>(null)
    val catalog: StateFlow<HomeCatalogState?> = mutableCatalog.asStateFlow()
    private var catalogJob: Job? = null

    fun openCatalog(ref: HomeCatalogRef, rowKey: String) {
        catalogJob?.cancel()
        catalogOriginRowKey = rowKey
        mutableCatalog.value = HomeCatalogState(ref)
        loadMoreCatalog()
    }

    fun closeCatalog() {
        catalogJob?.cancel()
        catalogJob = null
        mutableCatalog.value = null
        catalogOriginRowKey = null
    }

    fun loadMoreCatalog() {
        val current = mutableCatalog.value ?: return
        if (current.exhausted || catalogJob?.isActive == true) return
        mutableCatalog.value = current.copy(loading = true, failed = false)
        catalogJob = scope.launch {
            val services = client.services.value
            val addon = services?.registry?.addon(current.catalog.manifestUrl)
            suspend fun showPage(page: com.fourseveneightnine.tv.client.data.addons.CatalogPage, refreshing: Boolean) {
                val incoming = withContext(Dispatchers.Default) { page.items.map { it.toHomeCard() } }
                if (mutableCatalog.value?.catalog != current.catalog) return
                val seen = current.items.mapTo(mutableSetOf()) { it.key }
                mutableCatalog.value = current.copy(items = current.items + incoming.filter { seen.add(it.key) },
                    loading = refreshing, exhausted = incoming.isEmpty() || !page.hasMore,
                    nextSkip = current.nextSkip + page.items.size)
            }
            val page = withContext(Dispatchers.IO) {
                if (services == null || addon == null) null else runCatching {
                    services.client.catalog(addon, current.catalog.type, current.catalog.catalogId,
                        CatalogExtra(skip = current.nextSkip, genre = current.catalog.requiredGenre),
                        onCached = { showPage(it, refreshing = true) })
                }.getOrNull()
            }
            if (mutableCatalog.value?.catalog != current.catalog) return@launch
            if (page == null) {
                mutableCatalog.value = current.copy(loading = false, failed = true)
                return@launch
            }
            showPage(page, refreshing = false)
        }
    }

    private val mutableState = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = mutableState.asStateFlow()

    private var catalogRows: List<HomeRow.Posters> = emptyList()
    private var continueCards: List<HomeContinueCard> = emptyList()
    private val continueMetadataRequests = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()
    private val continueMetadataGate = Semaphore(2)
    private var folderCards: List<HomeFolderCard> = emptyList()
    private var shelfRows: List<HomeRow.Posters> = emptyList()
    private var savedRows: List<HomeRow.Posters> = emptyList()
    private var settingsLoaded = false
    private var savedReady = false
    private var continueReady = false
    private var foldersReady = false

    /**
     * The row the ring sits on. A removed row at or above it keeps its place (spec §3.7).
     *
     * Written under [publishGate] on a background dispatcher and read by [onRowFocused] on the
     * main thread, which is only a "has this changed" guard.
     */
    @Volatile
    private var focusedRowKey: String? = null
    private val publishGate = Mutex()

    /**
     * True once the first paint deadline has passed. Without it a television with no add-ons at all
     * would sweep its skeleton for ever: nothing is loading, and nothing is ever going to arrive.
     */
    private var settled = false

    fun start() {
        armSettleDeadline()
        scope.launch(Dispatchers.Default) {
            client.activeLibrary.ensureSystemCollections()
            client.activeLibrary.savedCollections().collect { collections ->
                publish { savedRows = HomePlan.savedRows(collections); savedReady = true }
            }
        }
        scope.launch(Dispatchers.Default) {
            val library = client.activeLibrary
            combine(library.continueWatching(), client.services) { items, services -> items to services }
                .collect { (items, services) ->
                    val cards = items.map { it.toHomeContinueCard() }
                    publish { continueCards = cards; continueReady = true }
                    if (services != null) cards.forEach { (card) ->
                        if (card.needsDisplayMetadata && continueMetadataRequests.add(card.key)) {
                            scope.launch(Dispatchers.Default) {
                                try {
                                    repeat(3) { attempt ->
                                        val meta = continueMetadataGate.withPermit { metadataFor(card, services, library) }
                                        if (!meta?.poster.isNullOrBlank()) return@launch
                                        if (attempt < 2) kotlinx.coroutines.delay(2_000L * (attempt + 1))
                                    }
                                } finally { continueMetadataRequests.remove(card.key) }
                            }
                        }
                    }
                }
        }
        scope.launch(Dispatchers.Default) {
            client.activeLibrary.collections().collect { list ->
                val cards = list.filter { it.pinnedHome }.map { it.toHomeFolderCard() }
                publish { folderCards = cards; foldersReady = true }
            }
        }
        // Dispatchers.Default, not the composition's Main scope. This mapping turns up to 124
        // shelves of up to 2,000 titles each into card models; on the main thread that is the
        // frame budget for several seconds and the box answers it with an ANR.
        scope.launch(Dispatchers.Default) {
            combine(client.snapshots.shelves(), client.snapshots.status()) { shelves, status ->
                // The private snapshot carries one Letterboxd shelf per list (124 on the owner's
                // box). Home shows the first few; every list stays reachable from Collections.
                var letterboxdShown = 0
                shelves.mapNotNull { shelf ->
                    if (shelf.kind == ShelfKind.LETTERBOXD) {
                        if (letterboxdShown >= HomePlan.MAX_LETTERBOXD_ROWS) return@mapNotNull null
                        letterboxdShown++
                    }
                    shelfRow(shelf, status.of(HomePlan.sourceOf(shelf.kind))?.state)
                }
            }.collect { rows ->
                ReceiverDiagnostics.record("home.shelves", "rows=${rows.size}")
                publish { shelfRows = rows }
            }
        }
        // The documented Home sequence (client-data API-B): hydrate paints from disk, then the
        // server is asked. `ClientGraph.start()` does the hydrate; without this the snapshot
        // shelves never arrive on a box that has not saved a generation yet.
        scope.launch(Dispatchers.Default) { runCatching { client.scheduler.onForeground().join() } }
        scope.launch(Dispatchers.Default) {
            // Inside the gate. Written outside it, a publish landing between this read and its
            // write lost that publish's rows (F47).
            // A trusted settings sync replaces DataServices and its registry. Switch to the new
            // registry so an already-open Home sees imports and removals without leaving the page.
            client.services.filterNotNull().collectLatest { services ->
                val registry = services.registry
                var loadedRevision = registry.catalogRefreshes.value
                combine(registry.addons, registry.catalogRefreshes) { _, revision ->
                    registry.catalogs() to revision
                }.distinctUntilChanged { (old, oldRevision), (new, newRevision) ->
                    oldRevision == newRevision && old.map { it.planKey() } == new.map { it.planKey() }
                }.collect { (catalogs, revision) ->
                    val refresh = revision != loadedRevision
                    loadedRevision = revision
                    publish { settingsLoaded = true }
                    loadCatalogs(catalogs, refresh = refresh)
                }
                }
        }
    }

    /** Fill gaps on existing Continue cards, including a row created by progress alone. */
    suspend fun metadataFor(card: HomeCard, services: ClientGraph.DataServices, library: LibraryRepository?, onBase: ((Meta) -> Unit)? = null): Meta? {
        return try {
            if (card.id.startsWith(com.fourseveneightnine.tv.client.playback.WatchlistSource.PREFIX)) return null
            val saved = client.savedCatalogItem(card.type, card.id)
            val id = saved?.imdbId ?: saved?.tmdbId?.let { "tmdb:$it" } ?: card.id.substringAfter("::")
            val metadata = services.meta.meta(card.type, id, saved?.tmdbId ?: card.tmdbID, onBase)
            if (metadata != null && card.needsDisplayMetadata) library?.fillRecentMetadata(card.id, metadata)
            metadata
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
    }

    /** Lets the skeleton stand for the deadline, then makes the screen say what it knows. */
    private fun armSettleDeadline() {
        scope.launch(Dispatchers.Default) {
            kotlinx.coroutines.delay(FIRST_PAINT_DEADLINE_MILLIS)
            settled = true
            publish()
        }
    }

    private fun Pair<Addon, AddonCatalog>.planKey(): String = HomePlan.catalogKey(first.manifestURL, second)

    private fun shelfRow(shelf: Shelf, state: SnapshotState?): HomeRow.Posters? {
        if (shelf.items.isEmpty()) return null
        // The label is hidden while that source is refreshing, and comes back only after 30
        // minutes (spec §15.6). It is a fact, not a fault.
        val label = if (state == SnapshotState.LOADING) null else Freshness.label(shelf.generatedAtMillis, now())
        val recoverPoster = shelf.kind == ShelfKind.LETTERBOXD || shelf.kind == ShelfKind.LETTERBOXD_FRIENDS
        return HomeRow.Posters(
            key = "shelf:" + shelf.id,
            title = shelf.title,
            items = shelf.items.map { it.toHomeCard(recoverPoster = recoverPoster) },
            staleLabel = label,
        )
    }

    private val inFlight = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

    private suspend fun loadCatalogs(catalogs: List<Pair<Addon, AddonCatalog>>, refresh: Boolean = false) {
        val services = client.services.value ?: return
        val plan = HomePlan.catalogSkeletons(catalogs, services.registry.catalogOrder())
        ReceiverDiagnostics.record("home.catalogs", "planned=${plan.size} declared=${catalogs.size}")
        if (plan.isEmpty()) {
            publish { catalogRows = emptyList() }
            return
        }
        // Keep what has already answered; only genuinely new keys arrive as skeletons.
        val answered = catalogRows.associateBy { it.key }
        publish { catalogRows = plan.map { row -> answered[row.key] ?: row } }

        val planned = plan.mapTo(mutableSetOf()) { it.key }
        catalogs.forEach { (addon, catalog) ->
            val key = HomePlan.catalogKey(addon.manifestURL, catalog)
            if (key !in planned) return@forEach
            if (!refresh && answered[key]?.loading == false) return@forEach
            if (!inFlight.add(key)) return@forEach
            // Dispatchers.IO, not the composition's Main scope. OkHttp answers off the main thread,
            // but the continuation — which is where a 2 MB catalog body is parsed into 100 DTOs —
            // resumes on whatever dispatcher launched it. Twelve of those on Main is five ANRs in a
            // row on the onn 4K Pro, which is exactly what the box reported.
            scope.launch(Dispatchers.IO) {
                val page = fetchGate.withPermit {
                    runCatching {
                        services.client.catalog(addon, catalog.type, catalog.id, CatalogExtra(genre = catalog.requiredBrowseGenre),
                            onCached = { cached ->
                                val cards = cached.items.map { it.toHomeCard() }
                                publish { catalogRows = HomePlan.applyResult(catalogRows, key, cards) }
                            })
                    }.getOrNull()
                }
                inFlight.remove(key)
                // Catalog ids and counts only. A manifest URL is a credential for AIOStreams and
                // MediaFusion, so it never reaches a breadcrumb.
                ReceiverDiagnostics.record(
                    "home.catalog.result",
                    "id=${catalog.id} type=${catalog.type} items=${page?.items?.size ?: -1}",
                )
                val cards = page?.items?.map { it.toHomeCard() }
                publish {
                    catalogRows = if (cards == null) {
                        HomePlan.applyFailure(catalogRows, key)
                    } else {
                        HomePlan.applyResult(catalogRows, key, cards)
                    }
                }
            }
        }
    }

    /** Four at a time. A television with eleven add-ons must not open eleven sockets at once. */
    private val fetchGate = Semaphore(MAX_PARALLEL_FETCHES)

    /**
     * The one place the row fields are written.
     *
     * Four coroutines on three dispatchers feed this screen. Taking the mutation inside the lock
     * means a read-modify-write of `catalogRows` from two catalog results landing together cannot
     * lose one of them.
     */
    private suspend fun publish(mutate: () -> Unit = {}) = publishGate.withLock {
        mutate()
        publishNow()
    }

    private fun publishNow() {
        val planned = HomePlan.rows(continueCards, folderCards, catalogRows, shelfRows, savedRows)
        val rows = HomePlan.visibleRows(planned, focusedRowKey)
        val shape = "total=${rows.size} catalogs=${catalogRows.size} shelves=${shelfRows.size} " +
            "continue=${continueCards.size} folders=${folderCards.size}"
        if (shape != lastLoggedShape) {
            lastLoggedShape = shape
            ReceiverDiagnostics.record("home.rows", shape)
        }
        mutableState.value = HomeState(
            rows = rows,
            settingsLoaded = settingsLoaded,
            loading = !(savedReady && continueReady && foldersReady) || (!settled && planned.none { it.itemCount > 0 }),
            libraryReady = savedReady && continueReady && foldersReady,
            failed = HomePlan.failed(settled, catalogRows, planned),
        )
    }

    /**
     * The row the ring is on, reported by the screen.
     *
     * It decides when a removed row may leave the list, and nothing else, so a move that changes
     * nothing publishes nothing. Horizontal moves inside one row never reach here.
     */
    fun onRowFocused(key: String) {
        if (key == focusedRowKey) return
        scope.launch(Dispatchers.Default) { publish { focusedRowKey = key } }
    }

    private var lastLoggedShape: String? = null

    private companion object {
        /** How long the skeleton is allowed to stand before the screen says what it knows. */
        const val FIRST_PAINT_DEADLINE_MILLIS = 2_500L

        /** Spec §9: the box has one radio and a small heap. Four sockets is the ceiling. */
        const val MAX_PARALLEL_FETCHES = 4
    }

    /**
     * The Retry button on the error state, spec §3.7.
     *
     * Every planned row goes back to loading and the first-paint deadline is re-armed, so the
     * screen answers with the skeleton it showed on a cold start. Emptying the row list instead
     * dropped the screen straight to "Add a catalog add-on", which is the wrong sentence for a
     * retry that has not answered yet.
     */
    fun retry() {
        scope.launch(Dispatchers.Default) {
            settled = false
            publish { catalogRows = catalogRows.map { it.copy(items = emptyList(), loading = true, removed = false) } }
            armSettleDeadline()
            client.scheduler.runBulkWork("home-retry") { client.snapshots.refresh(force = true) }
            val services = client.services.value ?: return@launch
            inFlight.clear()
            loadCatalogs(services.registry.catalogs())
        }
    }
}
