package com.tiop.core.data.pantry

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** A [QuickDishReader] that gives what the test sets, whatever the time and the count, for other modules' tests. */
class FakeQuickDishReader : QuickDishReader {
    /** What [quick] gives. */
    val dishes = MutableStateFlow<List<QuickDish>>(emptyList())

    override fun quick(maxMinutes: Int, count: Int): Flow<List<QuickDish>> = dishes
}
