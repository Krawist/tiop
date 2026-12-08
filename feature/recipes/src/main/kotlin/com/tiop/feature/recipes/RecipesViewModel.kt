package com.tiop.feature.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.catalogue.ExclusionRepository
import com.tiop.core.data.pantry.CookableReader
import com.tiop.core.engine.catalogue.ExclusionRules
import com.tiop.core.engine.model.DishSummary
import com.tiop.core.engine.text.searchKey
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

// « En moins de 20 minutes » and the chip « Rapide » keep the dishes made in this time or less.
private const val QUICK_MINUTES = 20
private const val QUICK_COUNT = 4
private const val PANTRY_COUNT = 4

// The kinds that make a dish sweet, as the sources write them.
private val SweetWords = setOf("dessert", "desserts", "sweet", "sucré", "cake", "gâteau")

private const val STOP_TIMEOUT_MILLIS = 5_000L

/**
 * « Recettes »: the dishes of the catalogue the user can eat, without those that break an exclusion. « Pour toi »
 * picks a few in an order that changes every day; « Toutes les recettes » searches and filters them all.
 */
@HiltViewModel
internal class RecipesViewModel @Inject constructor(
    dishes: DishRepository,
    exclusions: ExclusionRepository,
    rules: ExclusionRules,
    cookable: CookableReader,
    private val clock: Clock,
) : ViewModel(),
    RecipesActions {
    private val tab = MutableStateFlow(RecipesTab.ForYou)
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(RecipeFilter.All)
    private val surprises = MutableStateFlow(0)

    // The dishes shown, then those of « Avec ce que tu as » among them.
    private val allowed =
        combine(dishes.summaries, exclusions.exclusions, cookable.cookable(PANTRY_COUNT)) { summaries, excluded, made ->
            val shown = summaries
                .filter {
                    !it.dish.bought &&
                        rules.brokenBy(ingredients = it.ingredients, exclusions = excluded).isEmpty()
                }
                .map(::itemOf)
            val ids = shown.map { it.id }.toSet()
            shown to made.filter { it.dish.id in ids }.map(::itemOf)
        }

    val uiState: StateFlow<RecipesUiState> = combine(allowed, tab, query, filter, surprises) {
            (items, fromPantry),
            shownTab,
            text,
            chip,
            surprise,
        ->
        // The same order all day, so « Pour toi » does not change each time the tab opens.
        val ofTheDay = items.shuffled(Random(LocalDate.now(clock).toEpochDay()))
        val pick = ofTheDay.takeIf { it.isNotEmpty() }?.let { it[surprise % it.size] }
        RecipesUiState(
            loading = false,
            tab = shownTab,
            pick = pick,
            quick = ofTheDay.filter { it != pick && it.isQuick() }.take(QUICK_COUNT),
            fromPantry = fromPantry,
            query = text,
            filter = chip,
            sections = sectionsOf(items.filter { it.matches(query = text, filter = chip) }),
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        RecipesUiState(
            loading = true,
            tab = RecipesTab.ForYou,
            pick = null,
            quick = emptyList(),
            fromPantry = emptyList(),
            query = "",
            filter = RecipeFilter.All,
            sections = emptyList(),
        ),
    )

    override fun onTabSelected(selected: RecipesTab) {
        tab.value = selected
    }

    override fun onQueryChange(text: String) {
        query.value = text
    }

    override fun onFilterSelected(selected: RecipeFilter) {
        filter.value = selected
    }

    override fun onSurprise() {
        surprises.update { it + 1 }
    }
}

/** Reads the [summary] of a dish and creates its [RecipeItem]. */
private fun itemOf(summary: DishSummary) = RecipeItem(
    id = summary.dish.id,
    name = summary.dish.name,
    minutes = summary.dish.prepMinutes,
    source = summary.source,
    category = summary.dish.category,
    photoUrl = summary.dish.photoUrl,
)

/** Returns whether the dish is made in [QUICK_MINUTES] or less; a dish of unknown time is not. */
private fun RecipeItem.isQuick(): Boolean = minutes?.let { it <= QUICK_MINUTES } ?: false

/** Returns whether the dish is shown for the search [query] and the [filter]: its name holds the words searched. */
private fun RecipeItem.matches(query: String, filter: RecipeFilter): Boolean {
    val kept = when (filter) {
        RecipeFilter.All -> true
        RecipeFilter.Quick -> isQuick()
        RecipeFilter.Sweet -> category?.lowercase() in SweetWords
    }
    return kept && searchKey(name).contains(searchKey(query.trim()))
}

/** Returns the [items] by kind, the largest kind first and the dishes of no known kind last. */
private fun sectionsOf(items: Collection<RecipeItem>): List<RecipeSection> = items
    .groupBy { it.category }
    .map { (category, dishes) -> RecipeSection(category = category, items = dishes) }
    .sortedWith(compareBy<RecipeSection> { it.category == null }.thenByDescending { it.items.size })
