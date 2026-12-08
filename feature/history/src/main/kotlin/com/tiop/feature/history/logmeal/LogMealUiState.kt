package com.tiop.feature.history.logmeal

import com.tiop.core.engine.meal.PortionSize

/**
 * What « Enregistrer un repas » shows.
 *
 * @property loading Whether the guess is still being made.
 * @property guess The dish Tiop asks about, « C'est bien {dish} ? »; `null` when it has no idea.
 * @property reason Why it guesses it; `null` without a guess.
 * @property other The other dish offered: the second guess, or the one the user found with « Autre chose… »;
 *   `null` for none.
 * @property chosen The dish the user says they ate; `null` until they say.
 * @property size How big the portion was.
 * @property bought Whether the meal was bought.
 * @property price What it cost, as typed, in CFA francs.
 * @property place Where it was bought.
 * @property searching Whether the search of « Autre chose… » is open.
 * @property query What the user searches there.
 * @property results The dishes found there, at most 30.
 * @property saved Whether the meal is recorded, which closes the screen.
 * @property recognizing Whether Tiop is looking at the photo of the plate.
 * @property photoTaken Whether the user took a photo of the plate, kept with the meal.
 */
internal data class LogMealUiState(
    val loading: Boolean,
    val guess: DishChoice?,
    val reason: GuessReason?,
    val other: DishChoice?,
    val chosen: DishChoice?,
    val size: PortionSize,
    val bought: Boolean,
    val price: String,
    val place: MealPlace,
    val searching: Boolean,
    val query: String,
    val results: List<DishChoice>,
    val saved: Boolean,
    val recognizing: Boolean,
    val photoTaken: Boolean,
)
