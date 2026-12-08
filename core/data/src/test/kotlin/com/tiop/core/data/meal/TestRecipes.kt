package com.tiop.core.data.meal

import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.Recipe

/** Returns a recipe of the dish [id], without lines, to which meals and leftovers can link. */
internal fun recipe(id: String) = Recipe(
    dish = Dish(
        id = id,
        name = "my-name",
        servings = 4,
        prepMinutes = null,
        keepsDays = 2,
        tags = emptySet(),
        area = null,
        category = null,
        bought = false,
        photoUrl = null,
        videoUrl = null,
        userEdited = false,
        userRemoved = false,
    ),
    ingredients = emptyList(),
    steps = emptyList(),
    origins = emptyList(),
)
