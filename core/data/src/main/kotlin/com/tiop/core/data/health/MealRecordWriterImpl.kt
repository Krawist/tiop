package com.tiop.core.data.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.records.MealType as HealthMealType
import androidx.health.connect.client.records.NutritionRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.units.Energy
import androidx.health.connect.client.units.Mass
import com.tiop.core.engine.health.MealRecord
import com.tiop.core.engine.health.MealRecordRules
import com.tiop.core.engine.health.MealType
import com.tiop.core.engine.meal.MealLog
import com.tiop.core.engine.model.Nutrient
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Clock
import java.time.Duration
import javax.inject.Inject
import javax.inject.Singleton

// Health Connect wants a meal to last: one that takes no time is refused. A meal is said to take a quarter of an hour.
private val MealDuration: Duration = Duration.ofMinutes(15)

// Salt is 40 % sodium by weight: Health Connect counts sodium, Tiop counts salt.
private const val SODIUM_PER_SALT = 0.4

/** Default implementation for [MealRecordWriter], on the Health Connect client. */
@Singleton
internal class MealRecordWriterImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val rules: MealRecordRules,
    private val clock: Clock,
) : MealRecordWriter {
    private val client by lazy { HealthConnectClient.getOrCreate(context) }

    override suspend fun write(meal: MealLog, name: String, amounts: Map<Nutrient, Double?>) {
        // The time of the send makes each version higher than the last one.
        val record = rules.recordOf(
            meal = meal,
            name = name,
            amounts = amounts,
            zone = clock.zone,
            version = clock.millis(),
        )
        client.insertRecords(listOf(nutritionRecordOf(record)))
    }

    override suspend fun delete(clientRecordId: String) {
        client.deleteRecords(
            recordType = NutritionRecord::class,
            recordIdsList = emptyList(),
            clientRecordIdsList = listOf(clientRecordId),
        )
    }

    /** Reads the [record] of a meal and creates the nutrition record Health Connect stores. */
    private fun nutritionRecordOf(record: MealRecord): NutritionRecord {
        val amounts = record.amounts
        return NutritionRecord(
            startTime = record.eatenAt,
            startZoneOffset = record.offset,
            endTime = record.eatenAt.plus(MealDuration),
            endZoneOffset = record.offset,
            metadata = Metadata.manualEntry(
                clientRecordId = record.clientRecordId,
                clientRecordVersion = record.version,
            ),
            name = record.name,
            mealType = healthMealTypeOf(record.mealType),
            energy = amounts[Nutrient.Energy]?.let { Energy.kilocalories(it) },
            protein = amounts[Nutrient.Protein]?.let { Mass.grams(it) },
            totalCarbohydrate = amounts[Nutrient.Carbohydrates]?.let { Mass.grams(it) },
            totalFat = amounts[Nutrient.Fat]?.let { Mass.grams(it) },
            dietaryFiber = amounts[Nutrient.Fibre]?.let { Mass.grams(it) },
            sodium = amounts[Nutrient.Salt]?.let { Mass.grams(it * SODIUM_PER_SALT) },
            iron = amounts[Nutrient.Iron]?.let { Mass.milligrams(it) },
            calcium = amounts[Nutrient.Calcium]?.let { Mass.milligrams(it) },
            vitaminC = amounts[Nutrient.VitaminC]?.let { Mass.milligrams(it) },
            potassium = amounts[Nutrient.Potassium]?.let { Mass.milligrams(it) },
        )
    }

    /** Returns the meal type of Health Connect for [type]. */
    private fun healthMealTypeOf(type: MealType): Int = when (type) {
        MealType.Breakfast -> HealthMealType.MEAL_TYPE_BREAKFAST
        MealType.Lunch -> HealthMealType.MEAL_TYPE_LUNCH
        MealType.Dinner -> HealthMealType.MEAL_TYPE_DINNER
        MealType.Snack -> HealthMealType.MEAL_TYPE_SNACK
    }
}
