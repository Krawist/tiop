package com.tiop.feature.nutrition

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopListRow

/** Draws « Nutrition inconnue » with the [hint] that says why, when the ingredients do not tell what was eaten. */
@Composable
internal fun UnknownNutrition(hint: String) {
    TiopCard {
        TiopListRow(label = stringResource(R.string.nutrition_unknown), subtitle = hint, last = true)
    }
}
