package com.tiop.core.data.pantry

import kotlinx.coroutines.flow.Flow

/** The dishes made quickly that the user can eat: « Vite fait » of Aujourd'hui. */
interface QuickDishReader {
    /**
     * Up to [count] [QuickDish]es made in [maxMinutes] or less that break no exclusion, those with the fewest
     * ingredients missing from « Ton frigo » first, then the quickest. Again after each change.
     */
    fun quick(maxMinutes: Int, count: Int): Flow<List<QuickDish>>
}
