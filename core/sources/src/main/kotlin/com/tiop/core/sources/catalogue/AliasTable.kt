package com.tiop.core.sources.catalogue

import com.tiop.core.engine.normalize.AliasEntry

/** The names recipes use for the foods of the FAO table, shipped with the catalogue tool and the app. */
interface AliasTable {
    /** Reads the alias table and returns its entries, the ingredients named by their Tiop identifier. */
    fun load(): List<AliasEntry>
}
