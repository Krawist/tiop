package com.tiop.core.data.recognize

import com.tiop.core.engine.recognize.GuessConfidence
import com.tiop.core.engine.recognize.PhotoGuess

/** A [MealRecognizer] that sees the [guess] the test sets, for the tests of other modules. */
class FakeMealRecognizer : MealRecognizer {
    /** What [recognize] gives. */
    var guess = PhotoGuess(dishId = null, confidence = GuessConfidence.None, alternativeId = null)

    override suspend fun recognize(photo: ByteArray): PhotoGuess = guess
}
