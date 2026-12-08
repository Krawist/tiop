package com.tiop.core.data.pantry

import com.tiop.core.engine.pantry.PantryFood

/** Finds the foods of the food table in what the user says. */
interface PantryFinder {
    /** Reads what the user said, such as « des œufs et du riz », and returns the [PantryFood]s Tiop knows. */
    fun foodsIn(text: String): List<PantryFood>
}
