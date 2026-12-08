package com.tiop.feature.recipes.cooking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.pantry.PantryRepository
import com.tiop.core.engine.model.Recipe
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.Duration
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L
private const val TICK_MILLIS = 1_000L

// Navigation keeps the arguments of [com.tiop.feature.recipes.CookingRoute] under the names of its properties.
private const val DISH_ID_KEY = "dishId"
private const val FACTOR_KEY = "lineFactor"

/**
 * The cooking mode: one step at a time, with the ingredients it uses for the quantities of the recipe page and the
 * timer of its duration, which keeps ringing in a notification when the user leaves the app.
 */
@HiltViewModel
internal class CookingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    dishes: DishRepository,
    private val cookingLines: CookingLines,
    private val pantry: PantryRepository,
    private val alarm: CookingTimerAlarm,
    private val clock: Clock,
) : ViewModel() {
    private val dishId = checkNotNull(savedStateHandle.get<String>(DISH_ID_KEY)) { "No dish to cook" }
    private val factor = savedStateHandle.get<Double>(FACTOR_KEY) ?: 1.0
    private val step = MutableStateFlow(0)
    private val timer = MutableStateFlow<CookingTimer?>(null)
    private var dishName = ""

    private val recipe = flow {
        emit(dishes.getRecipe(dishId)?.takeIf { !it.dish.userRemoved && it.steps.isNotEmpty() })
    }

    // The time, each second, so the timer counts down on the screen.
    private val now = flow {
        while (true) {
            emit(clock.instant())
            delay(TICK_MILLIS)
        }
    }

    val uiState: StateFlow<CookingUiState?> = combine(recipe, step, timer, now) { loaded, index, running, instant ->
        loaded?.let { stateOf(recipe = it, index = index, running = running, now = instant) } ?: CookingUiState.Missing
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    /**
     * Reads the [recipe] and creates the state of its step at [index], with the [running] timer at [now]; the timer
     * of a step that names no duration is `null`.
     */
    private fun stateOf(recipe: Recipe, index: Int, running: CookingTimer?, now: Instant): CookingUiState.Step {
        dishName = recipe.dish.name
        val dishStep = recipe.steps[index]
        val lines = recipe.ingredients.map { it.text }
        val shownTimer = running ?: dishStep.durationSeconds?.let {
            CookingTimer(totalSeconds = it, endAt = null, pausedSeconds = it)
        }
        return CookingUiState.Step(
            name = recipe.dish.name,
            stepCount = recipe.steps.size,
            step = index,
            text = dishStep.text,
            ingredients = cookingLines.stepIngredients.linesOf(step = dishStep.text, lines = lines).map { line ->
                val scaled = cookingLines.scaler.scale(text = lines[line], factor = factor)
                // « 1 can » and « tuna », from « Tuna, drained »: the name without its notes.
                listOfNotNull(scaled.amount, scaled.name.substringBefore(',').lowercase()).joinToString(" ")
            },
            timer = shownTimer?.let {
                TimerUi(
                    totalSeconds = it.totalSeconds,
                    remainingSeconds = remainingOf(timer = it, now = now),
                    running = it.endAt != null,
                    started = running != null,
                )
            },
        )
    }

    /** Starts the timer of the step, or starts it again after a pause. */
    fun onStartTimer() {
        val state = uiState.value as? CookingUiState.Step
        state?.timer?.let { shown ->
            val endAt = clock.instant().plusSeconds(shown.remainingSeconds.toLong())
            timer.value = CookingTimer(totalSeconds = shown.totalSeconds, endAt = endAt, pausedSeconds = 0)
            alarm.schedule(endAt = endAt, dishName = state.name)
        }
    }

    /** Pauses the timer: it keeps the seconds left and rings no more until it starts again. */
    fun onPauseTimer() {
        timer.update { current ->
            current?.copy(endAt = null, pausedSeconds = remainingOf(timer = current, now = clock.instant()))
        }
        alarm.cancel()
    }

    /** Shows the next step; the timer of the step left stops. */
    fun onNext() {
        val state = uiState.value as? CookingUiState.Step
        state?.let { shown -> moveTo((shown.step + 1).coerceAtMost(shown.stepCount - 1)) }
    }

    /** Shows the step before; the timer of the step left stops. */
    fun onPrevious() {
        step.value.takeIf { it > 0 }?.let { moveTo(it - 1) }
    }

    /** Shows the step at [index], without the timer of the step left. */
    private fun moveTo(index: Int) {
        stopTimer()
        step.value = index
    }

    /** The user leaves the screen for another app: the timer goes on in a notification. */
    fun onScreenHidden() {
        timer.value?.endAt?.takeIf { it.isAfter(clock.instant()) }?.let {
            alarm.showCountdown(endAt = it, dishName = dishName)
        }
    }

    /** The user comes back to the screen: the timer shows on it again. */
    fun onScreenShown() {
        alarm.hideCountdown()
    }

    /**
     * The user leaves the cooking mode: the timer stops. When the dish is [cooked], what it used leaves « Ton frigo »,
     * saved even as the screen closes.
     */
    fun onLeave(cooked: Boolean) {
        stopTimer()
        if (cooked) viewModelScope.launch(NonCancellable) { pantry.useUp(dishId) }
    }

    /** Stops the timer and its alarm. */
    private fun stopTimer() {
        timer.value = null
        alarm.cancel()
    }
}

/** Returns the seconds the [timer] has left at [now], never less than zero. */
private fun remainingOf(timer: CookingTimer, now: Instant): Int = timer.endAt
    ?.let { Duration.between(now, it).seconds.toInt().coerceAtLeast(0) }
    ?: timer.pausedSeconds
