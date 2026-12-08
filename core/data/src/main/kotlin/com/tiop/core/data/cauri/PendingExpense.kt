package com.tiop.core.data.cauri

/**
 * An expense Tiop sends to Cauri when the user goes to buy a dish, for Cauri to keep until the user confirms it.
 *
 * @property reference Tiop's identifier of the expense, the same when the user taps « J'y vais » twice.
 * @property amountFcfa The estimated amount, in CFA francs.
 * @property merchant The name of the place.
 * @property latitude Where the place is; `null` for a shop of no known place.
 * @property longitude Where the place is; `null` for a shop of no known place.
 * @property note The name of the dish.
 */
data class PendingExpense(
    val reference: String,
    val amountFcfa: Int,
    val merchant: String,
    val latitude: Double?,
    val longitude: Double?,
    val note: String,
)
