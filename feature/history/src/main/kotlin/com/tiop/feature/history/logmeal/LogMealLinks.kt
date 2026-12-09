package com.tiop.feature.history.logmeal

/**
 * What « Enregistrer un repas » opens and leaves to.
 *
 * @property onClose Leaves without a meal.
 * @property onSaved Follows the meal recorded, with its dish.
 * @property onScan Opens the scan of a packaged food.
 * @property onScannedTaken Forgets the dish of the scan once it is chosen.
 */
internal data class LogMealLinks(
    val onClose: () -> Unit,
    val onSaved: (dishId: String?) -> Unit,
    val onScan: () -> Unit,
    val onScannedTaken: () -> Unit,
)
