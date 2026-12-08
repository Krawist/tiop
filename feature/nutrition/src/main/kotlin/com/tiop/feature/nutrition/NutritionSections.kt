package com.tiop.feature.nutrition

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopSection
import com.tiop.core.design.mascot.TiopSpeech
import com.tiop.core.design.nutrition.TiopNutrientRow
import com.tiop.core.design.nutrition.TiopNutritionSummary
import com.tiop.core.design.nutrition.nutrientFigure
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.nutrition.NutritionAdvice
import com.tiop.core.engine.nutrition.PortionNutrition

// The four figures of « L'essentiel », in the order of the summary.
private val ESSENTIALS = listOf(Nutrient.Energy, Nutrient.Protein, Nutrient.Carbohydrates, Nutrient.Fat)

/**
 * Draws the figures of the [nutrition] of a dish or a day: « L'essentiel », what Tiop says of it ([advice]),
 * « Fibres, vitamines et minéraux » and « À limiter ». Touching a figure gives its nutrient to [onOpenNutrient].
 */
@Composable
internal fun NutritionSections(
    nutrition: PortionNutrition,
    advice: NutritionAdvice,
    onOpenNutrient: (Nutrient) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4)) {
        TiopSection(title = stringResource(R.string.nutrition_essentials)) {
            TiopNutritionSummary(
                energy = nutrientFigure(Nutrient.Energy, nutrition),
                protein = nutrientFigure(Nutrient.Protein, nutrition),
                carbohydrates = nutrientFigure(Nutrient.Carbohydrates, nutrition),
                fat = nutrientFigure(Nutrient.Fat, nutrition),
                onClick = { onOpenNutrient(Nutrient.Energy) },
            )
        }
        adviceSentence(advice)?.let { TiopSpeech(text = it, mood = adviceMood(advice)) }
        NutrientList(
            title = stringResource(R.string.nutrition_details),
            nutrients = Nutrient.entries.filter { it !in ESSENTIALS && !it.limit },
            nutrition = nutrition,
            onOpenNutrient = onOpenNutrient,
        )
        NutrientList(
            title = stringResource(R.string.nutrition_limits),
            nutrients = Nutrient.entries.filter { it.limit },
            nutrition = nutrition,
            onOpenNutrient = onOpenNutrient,
        )
        Text(
            text = stringResource(R.string.nutrition_touch_hint),
            style = TiopTheme.type.caption,
            color = TiopTheme.inkMuted,
        )
    }
}

/** Draws the [nutrients] of the [nutrition] as rows of a card under its [title]. */
@Composable
private fun NutrientList(
    title: String,
    nutrients: List<Nutrient>,
    nutrition: PortionNutrition,
    onOpenNutrient: (Nutrient) -> Unit,
) {
    TiopSection(title = title) {
        TiopCard {
            nutrients.forEachIndexed { index, nutrient ->
                TiopNutrientRow(
                    figure = nutrientFigure(nutrient, nutrition),
                    onClick = { onOpenNutrient(nutrient) },
                    limit = nutrient.limit,
                    last = index == nutrients.lastIndex,
                )
            }
        }
    }
}
