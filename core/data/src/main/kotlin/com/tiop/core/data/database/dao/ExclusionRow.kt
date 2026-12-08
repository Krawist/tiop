package com.tiop.core.data.database.dao

import com.tiop.core.engine.model.Preparation

/**
 * An exclusion read with the name of its ingredient.
 *
 * @property ingredientId The excluded ingredient.
 * @property ingredientName Its name.
 * @property preparation The only preparation excluded; `null` for every form.
 * @property groupName The food the user chose; empty for the rows saved before it existed.
 */
internal data class ExclusionRow(
    val ingredientId: String,
    val ingredientName: String,
    val preparation: Preparation?,
    val groupName: String,
)
