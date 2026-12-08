package com.tiop.core.data.meal

import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.engine.suggest.SuggestionCandidate
import com.tiop.core.engine.week.BalanceRules
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Default implementation for [CandidateReader]. */
@Singleton
internal class CandidateReaderImpl @Inject constructor(
    dishes: DishRepository,
    private val ingredients: IngredientRepository,
    private val balance: BalanceRules,
) : CandidateReader {
    override val candidates: Flow<List<SuggestionCandidate>> = dishes.summaries.map { summaries ->
        val known = ingredients
            .getAll(summaries.flatMap { summary -> summary.ingredients.mapNotNull { it.ingredientId } })
            .associateBy { it.id }
        summaries.map { summary ->
            SuggestionCandidate(
                summary = summary,
                balance = balance.balanceOf(lines = summary.ingredients, ingredients = known),
                // Complete when every line has its ingredient and its grams, or counts nothing (water, a spice).
                nutritionKnown = summary.ingredients.isNotEmpty() &&
                    summary.ingredients.all {
                        it.gramsPerPortion == 0.0 || it.ingredientId != null && it.gramsPerPortion != null
                    },
            )
        }
    }
}
