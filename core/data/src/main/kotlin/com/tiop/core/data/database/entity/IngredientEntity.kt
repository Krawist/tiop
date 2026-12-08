package com.tiop.core.data.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource

/**
 * An ingredient and what 100 g of its edible part contain; every nutrient is `null` when unknown, never zero.
 *
 * @property id Stable identifier.
 * @property userId Identifier of the user who typed it; `null` for an ingredient of a shared table (FAO, Open Food
 *   Facts).
 * @property name Name shown to the user.
 * @property category Family of the ingredient.
 * @property energyKcal Energy in kilocalories.
 * @property proteinGrams Protein in grams.
 * @property carbohydratesGrams Carbohydrates in grams.
 * @property fatGrams Fat in grams.
 * @property fibreGrams Fibre in grams.
 * @property saltGrams Salt in grams.
 * @property sugarsGrams Sugars in grams.
 * @property ironMg Iron in milligrams.
 * @property calciumMg Calcium in milligrams.
 * @property vitaminCMg Vitamin C in milligrams.
 * @property potassiumMg Potassium in milligrams.
 * @property addedSugar Whether its sugars count as added sugars.
 * @property densityGramsPerMl Grams in one millilitre; `null` to use water's.
 * @property pieceGrams Average weight of one piece in grams; `null` when it is not counted by pieces.
 * @property source Where its data comes from.
 * @property sourceCode Its code in the source, such as the FAO code; `null` for a manual one.
 */
@Entity(tableName = "ingredients", indices = [Index("source", "sourceCode", unique = true)])
internal data class IngredientEntity(
    @PrimaryKey val id: String,
    val userId: String?,
    val name: String,
    val category: IngredientCategory,
    val energyKcal: Double?,
    val proteinGrams: Double?,
    val carbohydratesGrams: Double?,
    val fatGrams: Double?,
    val fibreGrams: Double?,
    val saltGrams: Double?,
    val sugarsGrams: Double?,
    val ironMg: Double?,
    val calciumMg: Double?,
    val vitaminCMg: Double?,
    val potassiumMg: Double?,
    val addedSugar: Boolean,
    val densityGramsPerMl: Double?,
    val pieceGrams: Double?,
    val source: IngredientSource,
    val sourceCode: String?,
)
