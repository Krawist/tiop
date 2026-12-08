package com.tiop.core.engine.normalize

import com.tiop.core.engine.model.Preparation

/**
 * A recipe line read into its parts.
 *
 * @property quantity How many [unit]s, the middle of a range, 1 for a unit without number; `null` when the line gives
 *   none, as « salt to taste ».
 * @property unit The unit; `null` for a count without unit, such as « 2 onions », or when there is no quantity.
 * @property name The ingredient as written, without quantity, notes and preparation, in lower case.
 * @property preparation Raw or cooked when the line says so; `null` otherwise.
 * @property optional Whether the line says the ingredient is optional, to taste or only to serve.
 * @property forFrying Whether the ingredient is for frying, such as « oil, for frying ».
 */
internal data class ParsedLine(
    val quantity: Double?,
    val unit: MeasureUnit?,
    val name: String,
    val preparation: Preparation?,
    val optional: Boolean,
    val forFrying: Boolean,
)
