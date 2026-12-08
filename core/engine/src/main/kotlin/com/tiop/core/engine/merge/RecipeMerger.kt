package com.tiop.core.engine.merge

import com.tiop.core.engine.model.Recipe

/** Finds the same dish coming from several sources and keeps it once, with all its origins. */
interface RecipeMerger {
    /**
     * Reads the [recipes] and creates the [MergedRecipes]: two recipes are merged when their names are close and they
     * share most of their main ingredients. The pairs of dish IDs in [refused] are never merged, which undoes a merge
     * of the build report, and neither is a recipe of the user (source [USER_SOURCE]).
     */
    fun merge(recipes: List<Recipe>, refused: Collection<Set<String>>): MergedRecipes

    companion object {
        /** The source of the recipes the user writes or imports. */
        const val USER_SOURCE = "user"
    }
}
