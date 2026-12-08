package com.tiop.core.sources.catalogue

import com.tiop.core.engine.normalize.AliasEntry

/** The names recipes use for the foods of the food tables, shipped with the catalogue tool and the app. */
interface AliasTable {
    /** Reads the alias table and returns its entries. */
    fun load(): List<AliasEntry>
}
