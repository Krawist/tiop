package com.tiop.feature.nutrition

import androidx.annotation.StringRes
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.R as DesignR
import com.tiop.core.design.nutrition.NutrientInfo
import com.tiop.core.design.nutrition.TiopNutrientInfoSheet
import com.tiop.core.design.nutrition.amountText
import com.tiop.core.design.nutrition.needExplanation
import com.tiop.core.design.nutrition.nutrientFigure
import com.tiop.core.design.nutrition.unitOf
import com.tiop.core.design.nutrition.zoneDetail
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.nutrition.PortionNutrition

/**
 * The sheet of the [open] nutrient in the [nutrition] of a portion or a day, eaten in the [period] such as « dans ta
 * portion »: its figure, what it is for, the user's need and where to find it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NutrientSheet(open: OpenNutrient, nutrition: PortionNutrition, period: String, onDismiss: () -> Unit) {
    val nutrient = open.nutrient
    val details = open.details
    val figure = nutrientFigure(nutrient, nutrition)
    val unit = unitOf(nutrient)
    TiopNutrientInfoSheet(
        figure = figure,
        info = NutrientInfo(
            period = period,
            zoneDetail = zoneDetail(figure = figure, limit = nutrient.limit),
            purpose = stringResource(purposeOf(nutrient)),
            need = details.basis?.let {
                needExplanation(
                    nutrient = nutrient,
                    basis = it,
                    goal = details.goal,
                    zone = details.zone,
                    adjusted = details.adjusted,
                )
            } ?: stringResource(DesignR.string.need_missing_profile),
            sources = details.sources.map {
                stringResource(R.string.nutrient_source, it.name, amountText(amount = it.amount, unit = unit))
            },
        ),
        onDismiss = onDismiss,
        limit = nutrient.limit,
    )
}

/** Returns what the [nutrient] is for, in two sentences at most. */
@StringRes
private fun purposeOf(nutrient: Nutrient): Int = when (nutrient) {
    Nutrient.Energy -> R.string.purpose_energy
    Nutrient.Protein -> R.string.purpose_protein
    Nutrient.Carbohydrates -> R.string.purpose_carbohydrates
    Nutrient.Fat -> R.string.purpose_fat
    Nutrient.Fibre -> R.string.purpose_fibre
    Nutrient.Salt -> R.string.purpose_salt
    Nutrient.AddedSugars -> R.string.purpose_added_sugars
    Nutrient.Iron -> R.string.purpose_iron
    Nutrient.Calcium -> R.string.purpose_calcium
    Nutrient.VitaminC -> R.string.purpose_vitamin_c
    Nutrient.Potassium -> R.string.purpose_potassium
}
