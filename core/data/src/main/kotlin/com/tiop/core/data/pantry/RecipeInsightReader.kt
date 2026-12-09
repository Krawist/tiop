package com.tiop.core.data.pantry

import kotlinx.coroutines.flow.Flow

/** Reads what the recipe cards say of each recipe: what the user has, and what one portion brings. */
interface RecipeInsightReader {
    /** The [RecipeInsight] of every recipe of the catalogue, by dish ID, kept up to date with the fridge and needs. */
    val insights: Flow<Map<String, RecipeInsight>>
}
