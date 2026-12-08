package com.tiop.core.sources.catalogue

import kotlinx.serialization.Serializable

/**
 * The alias table as `catalogue/aliases.json` stores it.
 *
 * @property version Raised each time the table changes.
 * @property aliases One entry per food.
 */
@Serializable
internal data class AliasTableFile(val version: Int, val aliases: List<AliasRow>)
