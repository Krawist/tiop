package com.tiop.core.engine.model

/**
 * A nutrient Tiop counts in meals. Energy is in kilocalories; iron, calcium, vitamin C and potassium in milligrams;
 * the others in grams.
 *
 * @property limit Whether the nutrient is one to limit: its good zone starts at zero, so it is never « not enough ».
 */
enum class Nutrient(val limit: Boolean = false) {
    Energy,
    Protein,
    Carbohydrates,
    Fat,
    Fibre,
    Salt(limit = true),
    AddedSugars(limit = true),
    Iron,
    Calcium,
    VitaminC,
    Potassium,
}
