package com.tiop.core.data.meal

import com.tiop.core.engine.meal.MealLog
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.meal.PortionSize
import java.time.Instant

/** A [MealLogger] that gives the [guessed] dishes and remembers what it logs, for the tests of other modules. */
class FakeMealLogger : MealLogger {
    /** What [guesses] gives. */
    var guessed: List<MealGuess> = emptyList()

    /** The entries logged, in order. */
    val logged = mutableListOf<MealEntry>()

    /** The meals deleted, in order. */
    val deleted = mutableListOf<MealLog>()

    /** The meals resized, with their new size, in order. */
    val resized = mutableListOf<Pair<MealLog, PortionSize>>()

    /** The names of the dishes created, in order. */
    val created = mutableListOf<String>()

    override suspend fun guesses(limit: Int): List<MealGuess> = guessed.take(limit)

    override suspend fun createDish(name: String): String {
        created += name
        return "created-${created.size}"
    }

    override suspend fun log(entry: MealEntry): MealLog {
        logged += entry
        return MealLog(
            id = "logged-${logged.size}",
            dishId = entry.dishId,
            eatenAt = Instant.EPOCH,
            portions = entry.size.factor,
            origin = if (entry.bought) MealOrigin.Bought else MealOrigin.Cooked,
            cookedBy = null,
            placeId = null,
            priceFcfa = entry.priceFcfa,
            photoUri = null,
            healthRecordId = "logged-${logged.size}",
            healthSentAt = null,
        )
    }

    override suspend fun delete(meal: MealLog) {
        deleted += meal
    }

    override suspend fun resize(meal: MealLog, size: PortionSize) {
        resized += meal to size
    }
}
