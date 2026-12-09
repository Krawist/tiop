package com.tiop.core.engine.tip

import com.tiop.core.engine.model.Nutrient

/**
 * A short nutrition tip of « Le savais-tu ? », which opens the sheet of its nutrient.
 *
 * @property nutrient The nutrient the tip speaks of.
 */
enum class NutritionTip(val nutrient: Nutrient) {
    /** Green leaves such as ndolé or folong bring iron. */
    GreensIron(Nutrient.Iron),

    /** Vegetables bring the fibre that keeps the stomach full. */
    GreensFibre(Nutrient.Fibre),

    /** Each main meal needs its protein: fish, meat, eggs or beans. */
    ProteinEachMeal(Nutrient.Protein),

    /** With few meals a day, each one must carry more protein. */
    ProteinFewMeals(Nutrient.Protein),

    /** A lemon or a tomato helps the body take the iron of leaves. */
    VitaminCWithLeaves(Nutrient.VitaminC),

    /** Bouillon cubes hold most of the salt of a sauce. */
    SaltCubes(Nutrient.Salt),

    /** Small fish eaten with their bones bring calcium. */
    CalciumSmallFish(Nutrient.Calcium),

    /** Plantain and avocado bring potassium. */
    PotassiumPlantain(Nutrient.Potassium),
}
