package com.tiop.feature.history.logmeal

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.meal.MealEntry
import com.tiop.core.data.meal.MealLogger
import com.tiop.core.engine.meal.PortionSize
import com.tiop.core.engine.recognize.GuessConfidence
import com.tiop.core.engine.text.searchKey
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val GUESSES = 2
private const val RESULTS = 30
private const val STOP_TIMEOUT_MILLIS = 5_000L

// Navigation keeps the arguments of [com.tiop.feature.history.LogMealRoute] under the names of its properties.
private const val DISH_ID_KEY = "dishId"
private const val COOKED_KEY = "cookedPortions"
private const val PLACE_ID_KEY = "placeId"
private const val EXPENSE_ID_KEY = "expenseId"
private const val PHOTO_KEY = "photo"
private const val PRICE_KEY = "priceFcfa"

/**
 * « Enregistrer un repas »: asks whether the meal is the dish Tiop guesses (the one just cooked, a leftover, a
 * frequent dish), lets the user find another or name a new one, then records it with its portion and its origin.
 */
@HiltViewModel
internal class LogMealViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val dishes: DishRepository,
    private val logger: MealLogger,
    private val tools: LogMealTools,
) : ViewModel(),
    LogMealActions {
    private val cookedId = savedStateHandle.get<String>(DISH_ID_KEY)

    /** Whether the screen was opened to take the photo of the plate first, from « Photo du plat ». */
    val photoFirst = savedStateHandle.get<Boolean>(PHOTO_KEY) ?: false
    private val cookedPortions = savedStateHandle.get<Int>(COOKED_KEY)?.takeIf { it > 0 }
    private val placeId = savedStateHandle.get<String>(PLACE_ID_KEY)
    private val expenseId = savedStateHandle.get<String>(EXPENSE_ID_KEY)
    private val expensePrice = savedStateHandle.get<Int>(PRICE_KEY)?.takeIf { it > 0 }

    // Where the photo of the plate is kept, saved with the meal.
    private var photoUri: String? = null

    /** « Où ? », for a bought meal. */
    val place = MealPlaceForm(
        places = tools.places,
        location = tools.location,
        rules = tools.rules,
        scope = viewModelScope,
        placeId = placeId,
    )

    private val form = MutableStateFlow(
        LogMealUiState(
            loading = true,
            guess = null,
            reason = null,
            other = null,
            chosen = null,
            size = PortionSize.Normal,
            // A meal noted from the page of a place, or for an expense of Cauri, was bought.
            bought = placeId != null || expenseId != null,
            price = expensePrice?.toString().orEmpty(),
            place = place.state.value,
            searching = false,
            query = "",
            results = emptyList(),
            saved = false,
            recognizing = false,
            photoTaken = false,
        ),
    )

    val uiState: StateFlow<LogMealUiState> = combine(form, dishes.summaries, place.state) { state, summaries, where ->
        val key = searchKey(state.query.trim())
        state.copy(
            place = where,
            results = if (state.searching && key.isNotEmpty()) {
                summaries.asSequence()
                    .filter { summary -> (summary.otherNames + summary.dish.name).any { searchKey(it).contains(key) } }
                    .take(RESULTS)
                    .map { DishChoice(id = it.dish.id, name = it.dish.name) }
                    .toList()
            } else {
                emptyList()
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), form.value)

    init {
        viewModelScope.launch {
            val guesses = logger.guesses(limit = GUESSES)
            val cooked = cookedId?.let { id ->
                dishes.getRecipe(id)?.dish?.let { DishChoice(id = it.id, name = it.name) }
            }
            val first = cooked ?: guesses.firstOrNull()?.let { DishChoice(id = it.dishId, name = it.name) }
            val second = guesses.firstOrNull { it.dishId != first?.id }?.takeIf { cooked == null }
            form.update {
                it.copy(
                    loading = false,
                    guess = first,
                    reason = when {
                        cooked != null -> GuessReason.Cooked
                        guesses.firstOrNull()?.leftover == true -> GuessReason.Leftover
                        first != null -> GuessReason.Frequent
                        else -> null
                    },
                    other = second?.let { guess -> DishChoice(id = guess.dishId, name = guess.name) },
                    chosen = first,
                )
            }
        }
    }

    override fun onChoose(choice: DishChoice) {
        form.update { state ->
            // A dish found with « Autre chose… » takes the place of the second guess.
            val other = if (choice == state.guess) state.other else choice
            state.copy(chosen = choice, other = other, searching = false, query = "")
        }
    }

    override fun onSearching(open: Boolean) {
        form.update { it.copy(searching = open, query = "") }
    }

    override fun onQueryChange(text: String) {
        form.update { it.copy(query = text) }
    }

    override fun onCreateDish() {
        val name = form.value.query.trim()
        if (name.isNotEmpty()) {
            viewModelScope.launch { onChoose(DishChoice(id = logger.createDish(name), name = name)) }
        }
    }

    override fun onSizeSelected(size: PortionSize) {
        form.update { it.copy(size = size) }
    }

    override fun onBoughtSelected(bought: Boolean) {
        form.update { it.copy(bought = bought) }
    }

    override fun onPriceChange(text: String) {
        form.update { it.copy(price = text.filter(Char::isDigit)) }
    }

    /** Chooses the dish of the packaged food [dishId] just scanned, which was bought. */
    fun onScannedDish(dishId: String) {
        viewModelScope.launch {
            dishes.getRecipe(dishId)?.dish?.let {
                onChoose(DishChoice(id = it.id, name = it.name))
                onBoughtSelected(true)
            }
        }
    }

    override fun onSave() {
        val state = form.value
        state.chosen?.let { chosen ->
            viewModelScope.launch {
                val boughtAt = if (state.bought) place.placeId() else null
                logger.log(
                    MealEntry(
                        dishId = chosen.id,
                        size = state.size,
                        bought = state.bought,
                        priceFcfa = state.price.toIntOrNull(),
                        placeId = boughtAt,
                        // The portions cooked count only for the dish just cooked.
                        cookedPortions = cookedPortions.takeIf { chosen.id == cookedId && !state.bought },
                        expenseId = expenseId,
                        photoUri = photoUri,
                    ),
                )
                form.update { it.copy(saved = true) }
            }
        }
    }

    override fun onPhoto(photo: ByteArray) {
        form.update { it.copy(recognizing = true) }
        viewModelScope.launch {
            photoUri = tools.photos.save(photo)
            val seen = tools.recognizer.recognize(photo)
            val choiceOf: suspend (String) -> DishChoice? = { id ->
                dishes.getRecipe(id)?.dish?.let { DishChoice(id = it.id, name = it.name) }
            }
            val dish = seen.dishId?.let { choiceOf(it) }
            val alternative = seen.alternativeId?.takeIf {
                seen.confidence == GuessConfidence.Medium
            }?.let { choiceOf(it) }
            form.update {
                it.copy(
                    recognizing = false,
                    photoTaken = true,
                    guess = dish ?: it.guess,
                    reason = if (dish != null) GuessReason.Photo else it.reason,
                    other = alternative ?: it.other,
                    chosen = dish ?: it.chosen,
                    // Nothing recognised: the user names the dish.
                    searching = dish == null,
                )
            }
        }
    }
}
