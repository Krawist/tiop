package com.tiop.core.sources.catalogue

import com.tiop.core.engine.normalize.AliasEntry
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json

private const val ALIASES_RESOURCE = "/catalogue/aliases.json"

/** Default implementation for [AliasTable], reading the table from the resources of this module. */
@Singleton
class AliasTableImpl @Inject constructor() : AliasTable {
    override fun load(): List<AliasEntry> {
        val text = checkNotNull(AliasTableImpl::class.java.getResourceAsStream(ALIASES_RESOURCE)) {
            "The alias table $ALIASES_RESOURCE is missing"
        }.bufferedReader().use { it.readText() }
        return Json.decodeFromString<AliasTableFile>(text).aliases.map { row ->
            AliasEntry(
                ingredientId = row.code?.let { "fao-$it" },
                names = row.names,
                densityGramsPerMl = row.density,
                pieceGrams = row.pieceGrams,
                canGrams = row.canGrams,
            )
        }
    }
}
