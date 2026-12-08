package com.tiop.core.data.adapt

import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.catalogue.ExclusionRepository
import com.tiop.core.data.discover.RecipeDiscovery
import com.tiop.core.data.pantry.PantryRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

/** Default implementation for [RecipeAdaptation]. */
@Singleton
internal class RecipeAdaptationImpl @Inject constructor(
    private val adapter: RecipeAdapter,
    private val dishes: DishRepository,
    private val exclusions: ExclusionRepository,
    private val pantry: PantryRepository,
    private val discovery: RecipeDiscovery,
) : RecipeAdaptation {
    override suspend fun propose(dishId: String, wish: String): AdaptOutcome = when {
        !adapter.canAdapt() -> AdaptOutcome.NeedsKey
        else -> dishes.getRecipe(dishId)?.let { recipe ->
            adapter.adapt(
                recipe = recipe,
                wish = wish.trim(),
                keptOut = exclusions.exclusions.first().map { it.group.ifEmpty { it.ingredientName } }.distinct(),
                fridge = pantry.items.first().filter { it.present }.map { it.label },
                // One adaptation per wish: asking the same again replaces nothing, it opens the same recipe.
                externalId = "$dishId-${wish.trim().lowercase().hashCode().toUInt()}",
            )
        }?.let { adapted ->
            AdaptOutcome.Proposed(dishId = discovery.setAside(adapted.recipe), changes = adapted.changes)
        } ?: AdaptOutcome.Failed
    }
}
