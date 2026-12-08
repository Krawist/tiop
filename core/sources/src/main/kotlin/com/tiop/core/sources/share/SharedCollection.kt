package com.tiop.core.sources.share

import kotlinx.serialization.Serializable

/**
 * A collection of recipes in a Tiop file.
 *
 * @property name Its name.
 * @property dishIds Its dishes, among the recipes of the file.
 */
@Serializable
data class SharedCollection(val name: String, val dishIds: List<String>)
