package com.tiop.core.engine.recipe

/** What stands out in one portion of a recipe for the user, said on its card. */
enum class RecipeHighlight {
    /** Too much fat for the user's day: « Beaucoup de gras ». */
    MuchFat,

    /** Enough protein for the user's day: « Bon en protéines ». */
    GoodProtein,

    /** Green vegetables in it: « Bon en légumes ». */
    GoodVegetables,

    /** No vegetables in it: « Peu de légumes ». */
    FewVegetables,

    /** Nothing stands out, but it is made in 20 minutes or less: « Rapide ». */
    Quick,
}
