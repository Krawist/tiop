package com.tiop.core.data.recognize

import com.tiop.core.engine.recognize.PhotoGuess

/** Picks, with a model, the dish of a photo among a few candidates. */
interface DishPicker {
    /** Returns whether photos can be read: a Claude key is saved. */
    suspend fun canPick(): Boolean

    /**
     * Shows the [photo] (a JPEG) to the model with the [candidates], dish ID to name, and the dishes of the [recent]
     * days, and returns the candidate it sees with its confidence; `null` when the model cannot answer.
     */
    suspend fun pick(photo: ByteArray, candidates: Map<String, String>, recent: List<String>): PhotoGuess?
}
