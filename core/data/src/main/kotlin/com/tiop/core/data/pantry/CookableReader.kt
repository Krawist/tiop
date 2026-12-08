package com.tiop.core.data.pantry

import com.tiop.core.engine.model.DishSummary
import kotlinx.coroutines.flow.Flow

/** The dishes the foods of « Ton frigo » make: « Avec ce que tu as ». */
interface CookableReader {
    /** Up to [count] dishes whose main ingredients are mostly in « Ton frigo », again after each change. */
    fun cookable(count: Int): Flow<List<DishSummary>>
}
