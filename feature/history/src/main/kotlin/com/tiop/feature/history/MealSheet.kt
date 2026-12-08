package com.tiop.feature.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.TiopBottomSheet
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.component.TiopSegmentedControl
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.meal.PortionSize
import kotlin.math.abs

/** The sheet of one meal: its portion, changed at once, and « Supprimer ce repas ». */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MealSheet(row: MealRow, actions: HistoryActions) {
    val size = PortionSize.entries.minBy { abs(it.factor - row.meal.portions) }
    TiopBottomSheet(
        title = row.dishName ?: stringResource(R.string.history_removed_dish),
        subtitle = mealMeta(row),
        onDismiss = { actions.onEdit(null) },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4)) {
            Text(
                text = stringResource(R.string.log_meal_portion),
                style = TiopTheme.type.label,
                color = TiopTheme.inkMuted,
            )
            TiopSegmentedControl(
                options = listOf(
                    stringResource(R.string.log_meal_size_small),
                    stringResource(R.string.log_meal_size_normal),
                    stringResource(R.string.log_meal_size_large),
                ),
                selected = size.ordinal,
                onSelect = { actions.onResize(PortionSize.entries[it]) },
            )
            TiopSecondaryButton(text = stringResource(R.string.history_delete), onClick = actions::onDelete)
        }
    }
}
