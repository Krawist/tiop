package com.tiop.core.data.pantry

import com.tiop.core.engine.catalogue.ExclusionRules
import com.tiop.core.engine.pantry.PantryRules
import javax.inject.Inject

/**
 * The rules [QuickDishReaderImpl] applies, together.
 *
 * @property exclusions Tells whether a dish holds a food the user never wants.
 * @property pantry Counts what « Ton frigo » lacks to make a dish.
 */
internal class QuickDishRules @Inject constructor(val exclusions: ExclusionRules, val pantry: PantryRules)
