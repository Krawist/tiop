package com.tiop.core.data.nutrition

import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.nutrition.NutrientSource
import com.tiop.core.engine.nutrition.NutrientSources
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

// « Où en trouver » lists five ingredients.
private const val SOURCE_COUNT = 5

/** Default implementation for [NutrientDetailsReader]. */
@Singleton
internal class NutrientDetailsReaderImpl @Inject constructor(
    private val dishes: DishRepository,
    private val ingredients: IngredientRepository,
    private val profiles: NutritionProfileRepository,
    private val needs: NeedsReader,
    private val sources: NutrientSources,
) : NutrientDetailsReader {
    override fun details(nutrient: Nutrient, date: LocalDate): Flow<NutrientDetails> = combine(
        profiles.profile,
        profiles.overrides,
        needs.needsOn(date),
        flow { emit(sourcesOf(nutrient)) },
    ) { profile, overrides, day, found ->
        NutrientDetails(
            basis = day.basis,
            goal = profile.goal,
            zone = day.zones[nutrient],
            adjusted = profile.goal == NutritionGoal.Custom && overrides.any { it.nutrient == nutrient },
            sources = found,
        )
    }

    /** Returns the ingredients of the dishes the user kept that bring the most of the [nutrient] per portion. */
    private suspend fun sourcesOf(nutrient: Nutrient): List<NutrientSource> {
        val lines = dishes.summaries.first().flatMap { it.ingredients }
        return sources.topSources(
            nutrient = nutrient,
            ingredients = ingredients.getAll(lines.mapNotNull { it.ingredientId }.distinct()),
            lines = lines,
            count = SOURCE_COUNT,
        )
    }
}
