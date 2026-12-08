package com.tiop.core.engine.normalize

/**
 * A recipe line as the recipe page shows it, for the portions chosen.
 *
 * @property name The ingredient as written, such as « Onions, finely chopped ».
 * @property amount How much of it, in the recipe's unit, such as « ½ pound » or « 2 »; `null` when the line gives no
 *   quantity, as « Salt to taste ».
 */
data class ScaledLine(val name: String, val amount: String?)
