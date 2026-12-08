package com.tiop.core.engine.source

import kotlinx.serialization.Serializable

/**
 * One ingredient line as a source wrote it, before it is matched to the composition table.
 *
 * @property text The whole line, such as « 2 onions, chopped », kept to show the cook.
 * @property name The ingredient's name when the source gives it apart, such as « Onion » on TheMealDB; `null` when it
 *   is only in [text].
 * @property measure The quantity when the source gives it apart, such as « 2 »; `null` when it is only in [text].
 */
@Serializable
data class RawIngredient(val text: String, val name: String?, val measure: String?)
