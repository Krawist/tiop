package com.tiop.core.data.pantry

import com.tiop.core.engine.model.DishSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** A [CookableReader] that gives what the test sets, whatever the count, for other modules' tests. */
class FakeCookableReader : CookableReader {
    /** What [cookable] gives. */
    val dishes = MutableStateFlow<List<DishSummary>>(emptyList())

    override fun cookable(count: Int): Flow<List<DishSummary>> = dishes
}
