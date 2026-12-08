package com.tiop.core.data.recognize

import com.tiop.core.engine.recognize.PhotoGuess

/** Tells the dish of the photo of a plate. */
interface MealRecognizer {
    /**
     * Reads the [photo] (a JPEG): first against the user's own photos, then, with a Claude key, by the model among
     * the likely dishes (leftovers, frequent dishes). Returns what it sees, with no dish when nothing matches.
     */
    suspend fun recognize(photo: ByteArray): PhotoGuess
}
