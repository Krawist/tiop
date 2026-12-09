package com.tiop.core.data.pantry

import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.data.nutrition.NeedsReader
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn

/** Default implementation for [RecipeInsightReader]. */
@Singleton
internal class RecipeInsightReaderImpl @Inject constructor(
    dishes: DishRepository,
    pantry: PantryRepository,
    needs: NeedsReader,
    private val ingredients: IngredientRepository,
    private val rules: RecipeInsightRules,
    private val clock: Clock,
) : RecipeInsightReader {
    // Computed away from the screen's thread: it reads every recipe of the catalogue.
    override val insights: Flow<Map<String, RecipeInsight>> =
        combine(dishes.summaries, pantry.items, needs.needsToday) { summaries, items, today ->
            val known = ingredients
                .getAll(summaries.flatMap { summary -> summary.ingredients.mapNotNull { it.ingredientId } }.distinct())
                .associateBy { it.id }
            val categories = known.mapValues { it.value.category }
            val present = items.filter { it.present }.map { it.ingredientId }.toSet()
            val standard = rules.mealPortions.standardPortions(userPortions = 1.0, date = LocalDate.now(clock))
            summaries.associate { summary ->
                val facts = rules.nutrition.factsOf(
                    lines = summary.ingredients,
                    ingredients = known,
                    portions = standard,
                )
                summary.dish.id to RecipeInsight(
                    missing = present.takeIf { it.isNotEmpty() }?.let {
                        rules.pantry.missingCount(dish = summary, present = it, categories = categories)
                    },
                    highlight = rules.highlights.highlightOf(
                        nutrition = rules.portions.nutritionOf(facts = facts, zones = today.zones),
                        balance = rules.balance.balanceOf(lines = summary.ingredients, ingredients = known),
                        minutes = summary.dish.prepMinutes,
                    ),
                )
            }
        }.flowOn(Dispatchers.Default)
}
