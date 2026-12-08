package com.tiop.core.data.recognize

import com.tiop.core.data.meal.MealLogger
import com.tiop.core.engine.recognize.GuessConfidence
import com.tiop.core.engine.recognize.PhotoGuess
import com.tiop.core.engine.recognize.PhotoRules
import javax.inject.Inject
import javax.inject.Singleton

// The model chooses among a short list: an open question gives unreliable answers on green sauces.
private const val CANDIDATES = 10

private val NoMatch = PhotoGuess(dishId = null, confidence = GuessConfidence.None, alternativeId = null)

/** Default implementation for [MealRecognizer]. */
@Singleton
internal class MealRecognizerImpl @Inject constructor(
    private val photos: MealPhotos,
    private val rules: PhotoRules,
    private val picker: DishPicker,
    private val logger: MealLogger,
) : MealRecognizer {
    override suspend fun recognize(photo: ByteArray): PhotoGuess {
        val local = photos.hashOf(photo)?.let { hash -> rules.closest(hash = hash, examples = photos.examples()) }
        return local?.let { PhotoGuess(dishId = it, confidence = GuessConfidence.High, alternativeId = null) }
            ?: picked(photo)
            ?: NoMatch
    }

    /** Asks the model which of the likely dishes the [photo] shows; `null` without a key or an answer. */
    private suspend fun picked(photo: ByteArray): PhotoGuess? = if (picker.canPick()) {
        val guesses = logger.guesses(limit = CANDIDATES)
        picker.pick(
            photo = photo,
            candidates = guesses.associate { it.dishId to it.name },
            recent = guesses.map { it.name },
        )
    } else {
        null
    }
}
