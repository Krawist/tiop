package com.tiop.feature.nutrition

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.nutrition.goalName
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.NutritionGoal

/**
 * Draws « Comparé à tes besoins du jour » with the [goal], and whether it is a [sportDay] or the needs [estimated]
 * for a partial profile, and « Changer », which [onChangeGoal] opens.
 */
@Composable
internal fun GoalCard(goal: NutritionGoal, sportDay: Boolean, estimated: Boolean, onChangeGoal: () -> Unit) {
    val name = goalName(goal)
    TiopCard {
        TiopListRow(
            label = stringResource(R.string.nutrition_compared),
            // A partial profile gives the needs of a reference adult: the user is asked to complete it.
            subtitle = when {
                estimated -> stringResource(R.string.nutrition_estimated, name)
                sportDay -> stringResource(R.string.nutrition_goal_sport_day, name)
                else -> name
            },
            value = stringResource(R.string.nutrition_change),
            valueColor = TiopTheme.palette.greenStrong,
            last = true,
            onClick = onChangeGoal,
        )
    }
}
