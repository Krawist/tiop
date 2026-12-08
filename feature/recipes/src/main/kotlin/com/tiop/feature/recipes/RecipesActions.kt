package com.tiop.feature.recipes

/** What the user does on « Recettes ». */
internal interface RecipesActions {
    /** Shows the view [selected]. */
    fun onTabSelected(selected: RecipesTab)

    /** Keeps what the user searches, as they type it. */
    fun onQueryChange(text: String)

    /** Keeps the dishes of the filter [selected]. */
    fun onFilterSelected(selected: RecipeFilter)

    /** « Surprends-moi »: picks the next dish of the day. */
    fun onSurprise()
}
