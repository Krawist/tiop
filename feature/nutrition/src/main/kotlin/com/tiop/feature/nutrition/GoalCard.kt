package com.tiop.feature.nutrition

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.nutrition.goalName
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.NutritionGoal

/**
 * Draws « Comparé à tes besoins du jour » with the [goal], and whether it is a [sportDay], and « Changer », which
 * [onChangeGoal] opens.
 */
@Composable
internal fun GoalCard(goal: NutritionGoal, sportDay: Boolean, onChangeGoal: () -> Unit) {
    val name = goalName(goal)
    TiopCard {
        TiopListRow(
            label = stringResource(R.string.nutrition_compared),
            subtitle = if (sportDay) stringResource(R.string.nutrition_goal_sport_day, name) else name,
            value = stringResource(R.string.nutrition_change),
            valueColor = TiopTheme.palette.terracottaStrong,
            last = true,
            onClick = onChangeGoal,
        )
    }
}
