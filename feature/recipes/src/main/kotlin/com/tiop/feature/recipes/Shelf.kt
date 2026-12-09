package com.tiop.feature.recipes

/** A section of « Pour toi », a row of recipes that scrolls sideways. */
internal enum class Shelf {
    /** « Avec ce que tu as »: the dishes the fridge makes, or nearly. */
    Fridge,

    /** « En moins de 20 minutes »: for the busy days. */
    Quick,

    /** « Plats du quotidien »: simple dishes, for one meal a day. */
    Everyday,

    /** « Plats camerounais »: to cook for two, or for two days. */
    Cameroonian,

    /** « Desserts »: for Sunday. */
    Desserts,

    /** « Nouveautés »: the recipes discovered on the sources. */
    News,
}
