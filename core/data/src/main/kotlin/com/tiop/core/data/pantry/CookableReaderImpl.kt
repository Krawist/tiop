package com.tiop.core.data.pantry

import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.engine.model.DishSummary
import com.tiop.core.engine.pantry.PantryRules
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Default implementation for [CookableReader]. */
@Singleton
internal class CookableReaderImpl @Inject constructor(
    private val dishes: DishRepository,
    private val ingredients: IngredientRepository,
    private val pantry: PantryRepository,
    private val rules: PantryRules,
) : CookableReader {
    override fun cookable(count: Int): Flow<List<DishSummary>> =
        combine(dishes.summaries, pantry.items) { summaries, items ->
            val present = items.filter { it.present }.map { it.ingredientId }.toSet()
            if (present.isEmpty()) {
                emptyList()
            } else {
                val used = summaries.flatMap { summary ->
                    summary.ingredients.mapNotNull { it.ingredientId }
                }.distinct()
                rules.cookable(
                    dishes = summaries,
                    present = present,
                    categories = ingredients.getAll(used).associate { it.id to it.category },
                    count = count,
                )
            }
        }
}
