package com.tiop.feature.history.logmeal

import com.tiop.core.engine.place.GeoPoint

/**
 * Where a bought meal comes from, in « Enregistrer un repas ».
 *
 * @property located Whether the position was asked for.
 * @property locating Whether the position is being read now.
 * @property position Where the phone is; `null` when unknown or not asked.
 * @property nearby The places offered, the nearest first, at most three.
 * @property chosenId The place the meal comes from; `null` for a new place, named [newName].
 * @property newName The name of the new place, as typed.
 */
internal data class MealPlace(
    val located: Boolean,
    val locating: Boolean,
    val position: GeoPoint?,
    val nearby: List<PlaceOption>,
    val chosenId: String?,
    val newName: String,
)
