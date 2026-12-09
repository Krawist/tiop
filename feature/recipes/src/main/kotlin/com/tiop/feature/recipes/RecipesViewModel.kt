package com.tiop.feature.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.catalogue.ExclusionRepository
import com.tiop.core.data.discover.DiscoveryResult
import com.tiop.core.data.discover.RecipeDiscovery
import com.tiop.core.data.pantry.RecipeInsight
import com.tiop.core.data.pantry.RecipeInsightReader
import com.tiop.core.engine.catalogue.ExclusionRules
import com.tiop.core.engine.model.DishSummary
import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.text.searchKey
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// « En moins de 20 minutes » and the chip « Rapide » keep the dishes made in this time or less.
private const val QUICK_MINUTES = 20

// Each section of « Pour toi » shows this many recipes at most.
private const val SHELF_COUNT = 8

// « Plats du quotidien » keep the dishes made in this time or less; « Avec ce que tu as », those missing this or less.
private const val EVERYDAY_MINUTES = 45
private const val FRIDGE_MISSING = 1

// The area of the Cameroonian dishes, as the sources and Tiop's own recipes write it.
private const val CAMEROONIAN = "Cameroonian"

// « Nouveautés » offers the recipes discovered made in an hour or less.
private const val NEWS_MINUTES = 60

// How long Tiop thinks before « Surprends-moi » shows the next dish.
private const val THINKING_MILLIS = 900L

// « Découvrir » asks again when the recipe found breaks an exclusion, a few times at most.
private const val DISCOVERY_TRIES = 3

// The kinds that make a dish sweet, as the sources write them.
private val SweetWords = setOf("dessert", "desserts", "sweet", "sucré", "cake", "gâteau")

private const val STOP_TIMEOUT_MILLIS = 5_000L

/**
 * « Recettes »: the dishes of the catalogue the user can eat, without those that break an exclusion. « Pour toi »
 * picks a few in an order that changes every day, and offers the recipes discovered; « Toutes les recettes » searches
 * and filters them all, then the sources on the internet.
 */
@HiltViewModel
internal class RecipesViewModel @Inject constructor(
    dishes: DishRepository,
    exclusions: ExclusionRepository,
    private val rules: ExclusionRules,
    insights: RecipeInsightReader,
    private val discovery: RecipeDiscovery,
    private val clock: Clock,
) : ViewModel(),
    RecipesActions {
    private val tab = MutableStateFlow(RecipesTab.ForYou)
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(RecipeFilter.All)
    private val surprises = MutableStateFlow(0)
    private val thinking = MutableStateFlow(false)
    private val online = MutableStateFlow<OnlineSearch?>(null)

    // The dishes shown, each with what the user has of it and what it brings.
    private val allowed =
        combine(dishes.summaries, exclusions.exclusions, insights.insights) { summaries, excluded, known ->
            summaries.filter { it.fits(excluded) }.map { itemOf(summary = it, insight = known[it.dish.id]) }
        }

    // The recipes discovered the user can eat.
    private val discovered = combine(dishes.discovered, exclusions.exclusions) { summaries, excluded ->
        summaries.filter { it.fits(excluded) }.map { itemOf(summary = it, insight = null) }
    }

    // The dishes of the catalogue, those of the fridge, and the recipes discovered.
    private val lists = combine(allowed, discovered) { items, found ->
        // The same order all day, so « Pour toi » does not change each time the tab opens.
        val ofTheDay = items.shuffled(Random(LocalDate.now(clock).toEpochDay()))
        Lists(items = items, ofTheDay = ofTheDay, found = found)
    }

    private val choices = combine(tab, query, filter, surprises, online) { shownTab, text, chip, surprise, search ->
        Choices(tab = shownTab, query = text, filter = chip, surprise = surprise, online = search)
    }

    val uiState: StateFlow<RecipesUiState> = combine(lists, choices, thinking) { read, chosen, pondering ->
        val items = read.items
        val ofTheDay = read.ofTheDay
        val found = read.found
        val pick = ofTheDay.takeIf { it.isNotEmpty() }?.let { it[chosen.surprise % it.size] }
        val search = chosen.online
        // A recipe of the sources may already be in the catalogue: it is shown from there.
        val reachable = (found + items).associateBy { it.id }
        val searched = searchKey(chosen.query.trim())
        val matching = items.filter {
            it.matches(searched = searched, filter = chosen.filter)
        }.sortedBy { it.searchName }
        val shown = matching.map { it.id }.toSet()
        RecipesUiState(
            loading = false,
            tab = chosen.tab,
            pick = pick,
            thinking = pondering,
            shelves = shelvesOf(ofTheDay = ofTheDay, pick = pick, found = found),
            fridgeEmpty = items.none { it.missing != null },
            query = chosen.query,
            filter = chosen.filter,
            found = matching,
            online = search?.status,
            onlineItems = search?.takeUnless { it.discovery }?.dishIds.orEmpty()
                .filterNot { it in shown }
                .mapNotNull { reachable[it] },
            opened = search?.takeIf { it.discovery }?.dishIds?.firstOrNull { it in reachable },
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        RecipesUiState(
            loading = true,
            tab = RecipesTab.ForYou,
            pick = null,
            thinking = false,
            shelves = emptyList(),
            fridgeEmpty = false,
            query = "",
            filter = RecipeFilter.All,
            found = emptyList(),
            online = null,
            onlineItems = emptyList(),
            opened = null,
        ),
    )

    override fun onTabSelected(selected: RecipesTab) {
        tab.value = selected
    }

    override fun onQueryChange(text: String) {
        query.value = text
        online.value = null
    }

    override fun onFilterSelected(selected: RecipeFilter) {
        filter.value = selected
    }

    // Tiop thinks a moment before the next dish shows, even though it is already known: the user sees it choose.
    override fun onSurprise() {
        if (!thinking.value) {
            thinking.value = true
            viewModelScope.launch {
                delay(THINKING_MILLIS)
                surprises.update { it + 1 }
                thinking.value = false
            }
        }
    }

    override fun onSearchOnline() {
        val text = query.value.trim()
        online.value = OnlineSearch(status = OnlineStatus.Searching, dishIds = emptyList(), discovery = false)
        viewModelScope.launch { online.value = searchOf(result = discovery.search(text), discovery = false) }
    }

    override fun onDiscover() {
        online.value = OnlineSearch(status = OnlineStatus.Searching, dishIds = emptyList(), discovery = true)
        viewModelScope.launch { online.value = searchOf(result = discoverAllowed(), discovery = true) }
    }

    override fun onDiscoveredOpened() {
        online.value = null
    }

    /**
     * The lists « Recettes » draws from, read once and kept while the user types.
     *
     * @property items The dishes of the catalogue the user can eat.
     * @property ofTheDay The same dishes in the order of the day.
     * @property found The recipes discovered the user can eat.
     */
    private data class Lists(val items: List<RecipeItem>, val ofTheDay: List<RecipeItem>, val found: List<RecipeItem>)

    /** Returns whether the dish is shown: not bought, and breaking none of the [exclusions]. */
    private fun DishSummary.fits(exclusions: Collection<Exclusion>): Boolean =
        !dish.bought && rules.brokenBy(ingredients = ingredients, exclusions = exclusions).isEmpty()

    /** Asks the sources for a random recipe until one breaks no exclusion, [DISCOVERY_TRIES] times at most. */
    private suspend fun discoverAllowed(): DiscoveryResult {
        var result: DiscoveryResult = DiscoveryResult.Found(emptyList())
        var tries = 0
        while (tries < DISCOVERY_TRIES && !result.isAllowed()) {
            result = discovery.discover()
            tries++
        }
        return result.takeIf { it.isAllowed() } ?: DiscoveryResult.Found(emptyList())
    }

    /** Returns whether the [DiscoveryResult] gives a recipe the user can eat, or says the sources are unreachable. */
    private suspend fun DiscoveryResult.isAllowed(): Boolean = when (this) {
        DiscoveryResult.Offline -> true
        is DiscoveryResult.Found -> lists.first().let { read -> (read.items + read.found).any { it.id in dishIds } }
    }
}

/**
 * What the user chose on « Recettes ».
 *
 * @property tab The view shown.
 * @property query What the user searches, as typed.
 * @property filter The active filter chip.
 * @property surprise How many times the user asked « Surprends-moi ».
 * @property online The search or discovery on the sources; `null` when there is none.
 */
private data class Choices(
    val tab: RecipesTab,
    val query: String,
    val filter: RecipeFilter,
    val surprise: Int,
    val online: OnlineSearch?,
)

/** Reads the [result] of the sources and creates the [OnlineSearch] it ends with. */
private fun searchOf(result: DiscoveryResult, discovery: Boolean) = when (result) {
    DiscoveryResult.Offline -> OnlineSearch(status = OnlineStatus.Offline, dishIds = emptyList(), discovery = discovery)
    is DiscoveryResult.Found -> OnlineSearch(
        status = OnlineStatus.Found,
        dishIds = result.dishIds,
        discovery = discovery,
    )
}

/** Reads the [summary] of a dish with its [insight] (`null` for none) and creates its [RecipeItem]. */
private fun itemOf(summary: DishSummary, insight: RecipeInsight?) = RecipeItem(
    id = summary.dish.id,
    name = summary.dish.name,
    searchName = searchKey(summary.dish.name),
    otherSearchNames = summary.otherNames.map(::searchKey),
    minutes = summary.dish.prepMinutes,
    source = summary.source,
    category = summary.dish.category,
    photoUrl = summary.dish.photoUrl,
    area = summary.dish.area,
    missing = insight?.missing,
    highlight = insight?.highlight,
)

/**
 * Returns the sections of « Pour toi » that hold recipes: those of the dishes in the order of the day [ofTheDay], the
 * quick ones without the dish [pick] already offered above them, then « Nouveautés » with the recipes [found] on the
 * sources.
 */
private fun shelvesOf(ofTheDay: List<RecipeItem>, pick: RecipeItem?, found: List<RecipeItem>): List<RecipeShelf> =
    listOf(
        RecipeShelf(
            shelf = Shelf.Fridge,
            items = ofTheDay.filter { it.fitsFridge() }.sortedBy { it.missing }.take(SHELF_COUNT),
        ),
        RecipeShelf(shelf = Shelf.Quick, items = ofTheDay.filter { it != pick && it.isQuick() }.take(SHELF_COUNT)),
        RecipeShelf(shelf = Shelf.Everyday, items = ofTheDay.filter { it.isEveryday() }.take(SHELF_COUNT)),
        RecipeShelf(shelf = Shelf.Cameroonian, items = ofTheDay.filter { it.area == CAMEROONIAN }.take(SHELF_COUNT)),
        RecipeShelf(shelf = Shelf.Desserts, items = ofTheDay.filter { it.isSweet() }.take(SHELF_COUNT)),
        RecipeShelf(
            shelf = Shelf.News,
            items = found.filter { item -> item.minutes?.let { it <= NEWS_MINUTES } ?: false }.take(SHELF_COUNT),
        ),
    ).filter { it.items.isNotEmpty() }

/** Returns whether the fridge lacks at most one of the dish's main ingredients. */
private fun RecipeItem.fitsFridge(): Boolean = missing?.let { it <= FRIDGE_MISSING } ?: false

/** Returns whether the dish is not sweet and made in [EVERYDAY_MINUTES] or less; a dish of unknown time is not. */
private fun RecipeItem.isEveryday(): Boolean = !isSweet() && minutes?.let { it <= EVERYDAY_MINUTES } ?: false

/** Returns whether the dish is a dessert or a sweet dish, from its kind. */
private fun RecipeItem.isSweet(): Boolean = category?.lowercase() in SweetWords

/** Returns whether the dish is made in [QUICK_MINUTES] or less; a dish of unknown time is not. */
private fun RecipeItem.isQuick(): Boolean = minutes?.let { it <= QUICK_MINUTES } ?: false

/**
 * Returns whether the dish is shown for the [searched] text, without case nor accents, and the [filter]: its name holds
 * the words searched.
 */
private fun RecipeItem.matches(searched: String, filter: RecipeFilter): Boolean {
    val kept = when (filter) {
        RecipeFilter.All -> true
        RecipeFilter.Quick -> isQuick()
        RecipeFilter.Sweet -> isSweet()
        RecipeFilter.Cameroonian -> area == CAMEROONIAN
        RecipeFilter.Fridge -> fitsFridge()
        RecipeFilter.Everyday -> isEveryday()
    }
    return kept && (searchName.contains(searched) || otherSearchNames.any { it.contains(searched) })
}
