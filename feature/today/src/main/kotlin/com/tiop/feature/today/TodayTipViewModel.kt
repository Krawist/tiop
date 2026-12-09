package com.tiop.feature.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.preferences.CoachTipRepository
import com.tiop.core.engine.model.CoachTip
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L

/** Whether « Aujourd'hui » shows Tiop's tip about the « + », the first time only. */
@HiltViewModel
internal class TodayTipViewModel @Inject constructor(private val tips: CoachTipRepository) : ViewModel() {
    /** Whether the tip shows; `false` while it is not known, so that it never flashes. */
    val shown: StateFlow<Boolean> = tips.shown
        .map { CoachTip.QuickAdd !in it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), false)

    /** Remembers the tip was seen. */
    fun onSeen() {
        viewModelScope.launch { tips.markShown(CoachTip.QuickAdd) }
    }
}
