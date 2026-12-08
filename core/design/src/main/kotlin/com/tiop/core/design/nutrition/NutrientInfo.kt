package com.tiop.core.design.nutrition

/**
 * The texts that explain one nutrient in its sheet.
 *
 * @property period When the amount was eaten, such as « aujourd'hui ».
 * @property zoneDetail The good zone and what is missing or exceeding, such as « Bon entre 86 et 158 g pour toi · il
 *   manque 8 g au minimum ».
 * @property purpose What the nutrient is for.
 * @property need How much the user needs, with the calculation.
 * @property sources Where to find the nutrient, each with its amount per portion, such as « Poisson braisé · 40 g ».
 */
data class NutrientInfo(
    val period: String,
    val zoneDetail: String,
    val purpose: String,
    val need: String,
    val sources: List<String>,
)
