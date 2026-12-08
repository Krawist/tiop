package com.tiop.feature.nutrition

import com.tiop.core.data.nutrition.NutrientDetailsReader
import com.tiop.core.engine.model.Nutrient
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val STOP_TIMEOUT_MILLIS = 5_000L

/**
 * The sheet of a nutrient on a nutrition page: which nutrient is open, with its details on [date] from [reader], kept
 * while the page's [scope] lives.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal class NutrientSheetHolder(reader: NutrientDetailsReader, date: LocalDate, scope: CoroutineScope) {
    private val opened = MutableStateFlow<Nutrient?>(null)

    /** The open sheet; `null` when none is, or while its details load. */
    val sheet: StateFlow<OpenNutrient?> = opened.flatMapLatest { nutrient ->
        nutrient?.let { reader.details(nutrient = it, date = date).map { details -> OpenNutrient(it, details) } }
            ?: flowOf(null)
    }.stateIn(scope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    /** Opens the sheet of the [nutrient], or closes the sheet when `null`. */
    fun open(nutrient: Nutrient?) {
        opened.value = nutrient
    }
}
