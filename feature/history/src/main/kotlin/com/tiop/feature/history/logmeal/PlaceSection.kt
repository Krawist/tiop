package com.tiop.feature.history.logmeal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.TiopFilterChip
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.component.TiopSection
import com.tiop.core.design.component.TiopTextField
import com.tiop.core.design.permission.rememberLocationRequest
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.feature.history.R

/**
 * Draws « Où ? » for a bought meal: first « Ajouter le lieu où je suis », which asks for the position, then the
 * places nearby and « Nouveau lieu » with its name.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PlaceSection(place: MealPlace, actions: MealPlaceActions) {
    TiopSection(title = stringResource(R.string.log_meal_place)) {
        if (!place.located && place.chosenId == null) {
            TiopSecondaryButton(
                text = stringResource(R.string.log_meal_place_locate),
                onClick = rememberLocationRequest(then = actions::onLocate),
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
                verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
            ) {
                place.nearby.forEach { option ->
                    TiopFilterChip(
                        label = option.minutes?.let { stringResource(R.string.log_meal_place_minutes, option.name, it) }
                            ?: option.name,
                        selected = option.id == place.chosenId,
                        onClick = { actions.onPlaceChosen(option.id) },
                    )
                }
                if (place.position != null) {
                    TiopFilterChip(
                        label = stringResource(R.string.log_meal_place_new),
                        selected = place.chosenId == null,
                        onClick = { actions.onPlaceChosen(null) },
                    )
                }
            }
            when {
                place.locating -> Text(
                    text = stringResource(R.string.log_meal_place_locating),
                    style = TiopTheme.type.caption,
                    color = TiopTheme.inkMuted,
                )
                place.chosenId != null -> Unit
                place.position != null -> TiopTextField(
                    value = place.newName,
                    onValueChange = actions::onPlaceNameChange,
                    label = stringResource(R.string.log_meal_place_name),
                )
                else -> Text(
                    text = stringResource(R.string.log_meal_place_unknown),
                    style = TiopTheme.type.caption,
                    color = TiopTheme.inkMuted,
                )
            }
        }
    }
}
