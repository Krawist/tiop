package com.tiop.core.data.pantry

import com.tiop.core.engine.normalize.PantryParser
import com.tiop.core.engine.pantry.PantryFood
import com.tiop.core.sources.catalogue.AliasTable
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Default implementation for [PantryFinder], on the alias table of the catalogue. A model could read more (TIO-07),
 * once a key is set.
 */
@Singleton
internal class PantryFinderImpl @Inject constructor(private val table: AliasTable, private val parser: PantryParser) :
    PantryFinder {
    // Read once, when first needed: the table is a resource of a few hundred entries.
    private val aliases by lazy { table.load() }

    override fun foodsIn(text: String): List<PantryFood> = parser.foodsIn(text = text, aliases = aliases)
}
