package com.tiop.feature.today.morning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.meal.MorningAnswerRepository
import com.tiop.core.engine.meal.MorningAnswer
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** « Question du matin »: saves what the user answers for today. */
@HiltViewModel
internal class MorningViewModel @Inject constructor(private val answers: MorningAnswerRepository, clock: Clock) :
    ViewModel() {
    /** Today, the day asked about. */
    val today: LocalDate = LocalDate.now(clock)

    private val answered = MutableStateFlow(false)

    /** Whether the answer is saved, so that the screen can close. */
    val saved: StateFlow<Boolean> = answered.asStateFlow()

    /** Saves the [answer] of today. */
    fun onAnswer(answer: MorningAnswer) {
        viewModelScope.launch {
            answers.save(date = today, answer = answer)
            answered.value = true
        }
    }
}
