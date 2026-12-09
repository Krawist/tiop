package com.tiop.feature.recipes

/** The filters of « Toutes les recettes », as chips or from « Tout voir » of a section of « Pour toi ». */
internal enum class RecipeFilter {
    /** « Tout »: every dish. */
    All,

    /** « Rapide »: the dishes made in 20 minutes or less. */
    Quick,

    /** « Camerounais »: the dishes of Cameroon. */
    Cameroonian,

    /** « Sucré »: the desserts and sweet dishes. */
    Sweet,

    /** « Avec ce que tu as »: the dishes that miss one main ingredient or none. */
    Fridge,

    /** « Plats du quotidien »: the dishes that are not sweet, made in 45 minutes or less. */
    Everyday,
}
