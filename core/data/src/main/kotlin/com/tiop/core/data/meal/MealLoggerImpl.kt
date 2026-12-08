package com.tiop.core.data.meal

import com.tiop.core.data.cauri.CauriExpenses
import com.tiop.core.data.health.MealSender
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.engine.meal.Leftover
import com.tiop.core.engine.meal.MealLog
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.meal.PortionRules
import com.tiop.core.engine.meal.PortionSize
import com.tiop.core.engine.merge.RecipeMerger
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.model.RecipeOrigin
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

// The frequent dishes are those of the last four weeks.
private val FrequentWindow = Duration.ofDays(28)

// A dish the user names keeps a day, as most dishes, until they say otherwise.
private const val NEW_DISH_KEEPS_DAYS = 1

/** Default implementation for [MealLogger]. */
@Singleton
internal class MealLoggerImpl @Inject constructor(
    stores: MealStores,
    private val preferences: UserPreferencesRepository,
    private val rules: PortionRules,
    private val sender: MealSender,
    private val expenses: CauriExpenses,
    private val clock: Clock,
) : MealLogger {
    private val meals = stores.meals
    private val leftovers = stores.leftovers
    private val dishes = stores.dishes

    override suspend fun guesses(limit: Int): List<MealGuess> {
        val today = LocalDate.now(clock)
        val now = clock.instant()
        val leftoverIds = rules.stillGood(leftovers = leftovers.leftovers.first(), today = today).map { it.dishId }
        val frequentIds = meals.mealsBetween(from = now.minus(FrequentWindow), to = now).first()
            .groupingBy { it.dishId }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
        return (leftoverIds + frequentIds).distinct()
            .mapNotNull { id -> dishes.getRecipe(id)?.dish?.takeIf { !it.userRemoved } }
            .take(limit)
            .map { MealGuess(dishId = it.id, name = it.name, leftover = it.id in leftoverIds) }
    }

    override suspend fun createDish(name: String): String {
        val id = "user-${UUID.randomUUID()}"
        dishes.saveRecipe(
            Recipe(
                dish = Dish(
                    id = id,
                    name = name.trim(),
                    servings = 1,
                    prepMinutes = null,
                    keepsDays = NEW_DISH_KEEPS_DAYS,
                    tags = emptySet(),
                    area = null,
                    category = null,
                    bought = false,
                    photoUrl = null,
                    videoUrl = null,
                    userEdited = true,
                    userRemoved = false,
                ),
                ingredients = emptyList(),
                steps = emptyList(),
                origins = listOf(
                    RecipeOrigin(
                        source = RecipeMerger.USER_SOURCE,
                        externalId = id,
                        url = "",
                        licence = null,
                        attribution = "",
                        revision = null,
                    ),
                ),
            ),
        )
        return id
    }

    override suspend fun log(entry: MealEntry): MealLog {
        val today = LocalDate.now(clock)
        val leftover = leftovers.getLeftover(entry.dishId)?.takeIf { !it.goodUntil.isBefore(today) }
        val origin = when {
            entry.bought -> MealOrigin.Bought
            leftover != null && entry.cookedPortions == null -> MealOrigin.Leftover
            else -> MealOrigin.Cooked
        }
        val id = UUID.randomUUID().toString()
        val meal = MealLog(
            id = id,
            dishId = entry.dishId,
            eatenAt = clock.instant(),
            portions = entry.size.factor,
            origin = origin,
            cookedBy = null,
            placeId = entry.placeId.takeIf { entry.bought },
            priceFcfa = entry.priceFcfa.takeIf { entry.bought },
            photoUri = entry.photoUri,
            // Stable, so a new send to Health Connect replaces this meal instead of adding it twice.
            healthRecordId = "tiop-meal-$id",
            healthSentAt = null,
        )
        meals.save(meal)
        sender.send(meal.id)
        entry.expenseId?.let { expenses.answer(id = it, mealId = meal.id) }
        when {
            origin == MealOrigin.Leftover && leftover != null -> rules.eat(
                leftover = leftover,
                portions = meal.portions,
            )
                ?.let { leftovers.save(it) }
                ?: leftovers.remove(entry.dishId)
            origin == MealOrigin.Cooked && entry.cookedPortions != null -> saveLeftoverOfCooking(
                dishId = entry.dishId,
                cooked = entry.cookedPortions,
                eaten = meal.portions,
                today = today,
            )
            else -> Unit
        }
        return meal
    }

    override suspend fun delete(meal: MealLog) {
        meals.delete(meal.id)
        // A meal never sent has nothing to delete in Health Connect.
        if (meal.healthSentAt != null) sender.delete(meal.healthRecordId)
        if (meal.origin == MealOrigin.Leftover) giveBack(meal = meal, portions = meal.portions)
    }

    override suspend fun resize(meal: MealLog, size: PortionSize) {
        meals.save(meal.copy(portions = size.factor))
        sender.send(meal.id)
        if (meal.origin == MealOrigin.Leftover) giveBack(meal = meal, portions = meal.portions - size.factor)
    }

    /**
     * Gives [portions] of the dish of the [meal] back to its leftover, or takes them from it when negative; a leftover
     * gone comes back, good until the dish no longer keeps after the meal.
     */
    private suspend fun giveBack(meal: MealLog, portions: Double) {
        val current = leftovers.getLeftover(meal.dishId)
        val keepsDays = dishes.getRecipe(meal.dishId)?.dish?.keepsDays ?: 0
        val goodUntil = current?.goodUntil
            ?: meal.eatenAt.atZone(clock.zone).toLocalDate().plusDays(keepsDays.toLong())
        val left = (current?.portions ?: 0.0) + portions
        if (left > 0.0) {
            leftovers.save(Leftover(dishId = meal.dishId, portions = left, goodUntil = goodUntil))
        } else {
            leftovers.remove(meal.dishId)
        }
    }

    /**
     * Saves what is left of the dish [dishId] once [cooked] portions were made today and the household ate: the user
     * [eaten] portions, the others one each.
     */
    private suspend fun saveLeftoverOfCooking(dishId: String, cooked: Int, eaten: Double, today: LocalDate) {
        val household = preferences.householdSize.first()
        dishes.getRecipe(dishId)?.dish?.let { dish ->
            rules.leftoverAfterCooking(
                dish = dish,
                cooked = cooked.toDouble(),
                eaten = household - 1 + eaten,
                date = today,
            )?.let { leftovers.save(it) }
        }
    }
}
