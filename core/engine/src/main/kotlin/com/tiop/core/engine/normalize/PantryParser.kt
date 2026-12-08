package com.tiop.core.engine.normalize

import com.tiop.core.engine.pantry.PantryFood

/** Finds the foods in what the user says when they open the fridge. */
interface PantryParser {
    /**
     * Reads the [text] the user said, such as « Il y a des œufs, une boîte de thon et des tomates », and returns the
     * [PantryFood]s whose names the [aliases] know, each once, in the order said.
     */
    fun foodsIn(text: String, aliases: Collection<AliasEntry>): List<PantryFood>
}
