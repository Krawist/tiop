package com.tiop.feature.recipes.pantry

import com.tiop.core.engine.pantry.PantryItem

/**
 * What « Ton frigo » can do.
 *
 * @property onBack Leaves the page.
 * @property onSeeDishes Shows the dishes the foods there make.
 * @property onToggle Ticks a food, or unticks it.
 * @property onAskChange Keeps what the user types.
 * @property onSay Reads what the user said or typed, and ticks the foods in it.
 */
internal data class PantryActions(
    val onBack: () -> Unit,
    val onSeeDishes: () -> Unit,
    val onToggle: (PantryItem) -> Unit,
    val onAskChange: (String) -> Unit,
    val onSay: (String) -> Unit,
)
