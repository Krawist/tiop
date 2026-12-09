package com.tiop.core.data.pantry

import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.catalogue.ExclusionRepository
import com.tiop.core.data.catalogue.IngredientRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Default implementation for [QuickDishReader]. */
@Singleton
internal class QuickDishReaderImpl @Inject constructor(
    private val dishes: DishRepository,
    private val exclusions: ExclusionRepository,
    private val ingredients: IngredientRepository,
    private val pantry: PantryRepository,
    private val rules: QuickDishRules,
) : QuickDishReader {
    override fun quick(maxMinutes: Int, count: Int): Flow<List<QuickDish>> =
        combine(dishes.summaries, exclusions.exclusions, pantry.items) { summaries, excluded, items ->
            val present = items.filter { it.present }.map { it.ingredientId }.toSet()
            val quick = summaries.filter { summary ->
                summary.dish.prepMinutes?.let { it <= maxMinutes } == true &&
                    rules.exclusions.brokenBy(summary.ingredients, excluded).isEmpty()
            }
            val used = quick.flatMap { summary -> summary.ingredients.mapNotNull { it.ingredientId } }.distinct()
            val categories = ingredients.getAll(used).associate { it.id to it.category }
            quick.map { summary ->
                QuickDish(
                    summary = summary,
                    // An empty fridge tells nothing: no dish is said to lack everything.
                    missing = present.takeIf { it.isNotEmpty() }?.let {
                        rules.pantry.missingCount(dish = summary, present = it, categories = categories)
                    },
                )
            }.sortedWith(
                compareBy<QuickDish, Int?>(nullsLast()) { it.missing }
                    .thenBy { it.summary.dish.prepMinutes }
                    .thenBy { it.summary.dish.name },
            ).take(count)
        }
}
