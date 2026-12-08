package com.tiop.core.data.pantry

import com.tiop.core.engine.pantry.PantryFood

/** A [PantryFinder] that finds what the test sets, whatever is said, for other modules' tests. */
class FakePantryFinder : PantryFinder {
    /** What [foodsIn] gives. */
    var foods: List<PantryFood> = emptyList()

    override fun foodsIn(text: String): List<PantryFood> = foods
}
