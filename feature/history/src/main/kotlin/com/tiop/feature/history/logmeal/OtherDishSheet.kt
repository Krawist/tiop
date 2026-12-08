package com.tiop.feature.history.logmeal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.TiopBottomSheet
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopSearchField
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.permission.rememberCameraRequest
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.feature.history.R

/**
 * « Autre chose… »: « Scanner un emballage », which asks for the camera then gives way to [onScan], a search of the
 * dishes, each found one a row the user picks, and a last row that adds a dish named as searched.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OtherDishSheet(state: LogMealUiState, actions: LogMealActions, onScan: () -> Unit) {
    val scan = rememberCameraRequest { allowed ->
        if (allowed) {
            actions.onSearching(false)
            onScan()
        }
    }
    TiopBottomSheet(title = stringResource(R.string.log_meal_other_title), onDismiss = { actions.onSearching(false) }) {
        Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
            TiopSecondaryButton(text = stringResource(R.string.scan_open), onClick = scan)
            TiopSearchField(
                value = state.query,
                onValueChange = actions::onQueryChange,
                placeholder = stringResource(R.string.log_meal_search),
            )
            if (state.query.isNotBlank()) {
                TiopCard {
                    state.results.forEach { dish ->
                        TiopListRow(label = dish.name, onClick = { actions.onChoose(dish) })
                    }
                    TiopListRow(
                        label = stringResource(R.string.log_meal_create, state.query.trim()),
                        onClick = actions::onCreateDish,
                        last = true,
                    )
                }
            }
        }
    }
}
