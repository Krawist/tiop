package com.tiop.core.data.discover

import com.tiop.core.data.translate.RecipeTranslator
import javax.inject.Inject

/**
 * What a model does for the recipes kept aside, when a key is saved.
 *
 * @property picker Matches the lines no alias knows.
 * @property translator Translates the recipe into French and English.
 */
internal class DiscoveryModels @Inject constructor(val picker: LinePicker, val translator: RecipeTranslator)
