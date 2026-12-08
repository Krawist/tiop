package com.tiop.core.data.shopping

import com.tiop.core.data.cauri.PendingExpense
import com.tiop.core.data.database.LOCAL_USER_ID
import com.tiop.core.data.database.entity.ShoppingMarkEntity
import com.tiop.core.data.plan.WeekPlanReader
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.engine.meal.PortionRules
import com.tiop.core.engine.pantry.PantryItem
import com.tiop.core.engine.plan.PlanKind
import com.tiop.core.engine.plan.PlannedDay
import com.tiop.core.engine.shopping.Shop
import com.tiop.core.engine.shopping.ShoppingRules
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

private const val CUSTOM = "custom-"

/** Default implementation for [ShoppingReader]. */
@Singleton
internal class ShoppingReaderImpl @Inject constructor(
    private val plan: WeekPlanReader,
    private val stores: ShoppingStores,
    private val preferences: UserPreferencesRepository,
    private val portions: PortionRules,
    private val rules: ShoppingRules,
) : ShoppingReader {
    override fun items(today: LocalDate): Flow<List<ShoppingItem>> = combine(
        plan.plan(today),
        stores.pantry.items,
        combine(preferences.mealsPerDay, preferences.householdSize, ::Pair),
        stores.dao.observeWeek(userId = LOCAL_USER_ID, weekStart = mondayOf(today)),
    ) { days, fridge, (meals, household), marks ->
        val toCook = days.filter { it.kind == PlanKind.Cook && !it.date.isBefore(today) && it.dishId != null }
        val recipes = toCook.mapNotNull { day -> recipeOf(day, meals = meals, household = household) }
        val ids = recipes.flatMap { (recipe, _) -> recipe.ingredients.mapNotNull { it.ingredientId } }
        val needs = rules.needsOf(
            recipes = recipes,
            ingredients = stores.ingredients.getAll(ids.distinct()).associateBy { it.id },
            // A food ticked this week went into the fridge but stays on the list, bought.
            inFridge = fridge.filter { it.present }.map { it.ingredientId }.toSet() -
                marks.filter { it.ticked }.map { it.key }.toSet(),
        )
        val byKey = marks.associateBy { it.key }
        needs.map { need ->
            val mark = byKey[need.ingredientId]
            ShoppingItem(
                key = need.ingredientId,
                ingredientId = need.ingredientId,
                name = need.name,
                grams = need.grams,
                pieces = need.pieces,
                quantity = null,
                shop = need.shop,
                priceFcfa = mark?.priceFcfa,
                ticked = mark?.ticked ?: false,
                custom = false,
            )
        } + marks.filter { it.custom }.map { it.toItem() }
    }

    override suspend fun tick(today: LocalDate, item: ShoppingItem, ticked: Boolean) {
        stores.dao.save(item.toMark(today).copy(ticked = ticked))
        // A food bought is in the fridge: the list no longer asks for it, and the dishes it makes come first.
        item.ingredientId?.takeIf { ticked }?.let { id ->
            val label = stores.pantry.items.first().firstOrNull { it.ingredientId == id }?.label ?: item.name
            stores.pantry.save(listOf(PantryItem(ingredientId = id, label = label, present = true)))
        }
    }

    override suspend fun setPrice(today: LocalDate, item: ShoppingItem, priceFcfa: Int?) {
        stores.dao.save(item.toMark(today).copy(priceFcfa = priceFcfa))
    }

    override suspend fun add(today: LocalDate, text: String) {
        val food = stores.finder.foodsIn(text).firstOrNull()
        val category = food?.let { stores.ingredients.get(it.ingredientId)?.category }
        stores.dao.save(
            ShoppingMarkEntity(
                userId = LOCAL_USER_ID,
                weekStart = mondayOf(today),
                key = CUSTOM + UUID.randomUUID(),
                name = text.trim(),
                quantity = null,
                shop = category?.let(rules::shopOf) ?: Shop.Market,
                ticked = false,
                priceFcfa = null,
                custom = true,
            ),
        )
    }

    override suspend fun remove(today: LocalDate, item: ShoppingItem) {
        stores.dao.delete(userId = LOCAL_USER_ID, weekStart = mondayOf(today), key = item.key)
    }

    override suspend fun sendToCauri(today: LocalDate, items: Collection<ShoppingItem>): Int = items
        .filter { it.ticked && it.priceFcfa != null }
        .count { item ->
            stores.cauri.sendPendingExpense(
                PendingExpense(
                    // The same for the item all week, so a second send replaces the expense in Cauri.
                    reference = "tiop-shop-${mondayOf(today)}-${item.key}",
                    amountFcfa = item.priceFcfa ?: 0,
                    merchant = if (item.shop == Shop.Market) MARKET else SUPERMARKET,
                    latitude = null,
                    longitude = null,
                    note = item.name,
                ),
            )
        }

    /**
     * Returns the recipe of the dish of the [day] with the portions it is cooked for: the user's portion for [meals]
     * a day, for the [household], for the days it covers.
     */
    private suspend fun recipeOf(day: PlannedDay, meals: Int, household: Int) = day.dishId?.let { id ->
        stores.dishes.getRecipe(id)?.let { recipe ->
            val portion = portions.mealPortion(mealsPerDay = meals, sportDay = false)
            recipe to portions.portionsToCook(mealPortion = portion, householdSize = household, days = day.days)
        }
    }

    /** Returns the mark of this item in the week of [today], as it stands. */
    private fun ShoppingItem.toMark(today: LocalDate) = ShoppingMarkEntity(
        userId = LOCAL_USER_ID,
        weekStart = mondayOf(today),
        key = key,
        name = if (custom) name else "",
        quantity = quantity,
        shop = shop,
        ticked = ticked,
        priceFcfa = priceFcfa,
        custom = custom,
    )

    private companion object {
        const val MARKET = "Marché"
        const val SUPERMARKET = "Carrefour"
    }
}

/** Returns the Monday of the week of [day]. */
private fun mondayOf(day: LocalDate): LocalDate = day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

/** Reads this mark of an item added by hand and creates its [ShoppingItem]. */
private fun ShoppingMarkEntity.toItem() = ShoppingItem(
    key = key,
    ingredientId = null,
    name = name,
    grams = null,
    pieces = null,
    quantity = quantity,
    shop = shop,
    priceFcfa = priceFcfa,
    ticked = ticked,
    custom = true,
)
