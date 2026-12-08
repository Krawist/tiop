package com.tiop.core.engine.recognize

/**
 * The dish Tiop sees in the photo of a plate.
 *
 * @property dishId The dish it sees; `null` when none matches.
 * @property confidence How sure it is.
 * @property alternativeId The second dish it may be; `null` for none.
 */
data class PhotoGuess(val dishId: String?, val confidence: GuessConfidence, val alternativeId: String?)
