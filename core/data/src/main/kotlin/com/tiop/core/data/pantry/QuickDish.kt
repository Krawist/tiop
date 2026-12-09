package com.tiop.core.data.pantry

import com.tiop.core.engine.model.DishSummary

/**
 * A dish made quickly, with what « Ton frigo » lacks to make it.
 *
 * @property summary The dish with its source and its lines.
 * @property missing How many of its main ingredients are not in « Ton frigo »; `null` when the fridge is empty.
 */
data class QuickDish(val summary: DishSummary, val missing: Int?)
