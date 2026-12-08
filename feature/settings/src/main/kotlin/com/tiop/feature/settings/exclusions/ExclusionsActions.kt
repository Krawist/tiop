package com.tiop.feature.settings.exclusions

import com.tiop.core.engine.model.Ingredient

/**
 * What the user can do on « Jamais dans mes plats ».
 *
 * @property onQueryChange Keeps what the user searches.
 * @property onToggle Ticks or unticks one variant.
 * @property onToggleAll Ticks every variant found, or unticks them all.
 * @property onRawOnlyChange Keeps the ticked foods out only raw, or in every form.
 * @property onExclude Keeps the ticked variants out.
 * @property onRemove Lets a food back into the dishes.
 */
internal data class ExclusionsActions(
    val onQueryChange: (String) -> Unit,
    val onToggle: (Ingredient) -> Unit,
    val onToggleAll: () -> Unit,
    val onRawOnlyChange: (Boolean) -> Unit,
    val onExclude: () -> Unit,
    val onRemove: (ExclusionGroup) -> Unit,
)
