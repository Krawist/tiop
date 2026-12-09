package com.tiop.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.R as DesignR
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopProfileCard
import com.tiop.core.design.component.TiopSettingsRow
import com.tiop.core.design.component.TiopSettingsSection
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Cuisine

/**
 * Draws the card of the user, which opens the entry of the first name, then « Toi »: « Santé et nutrition », which
 * [onOpenHealth] opens, and the meals per day, the household and the base cuisine, each opening its sheet with
 * [onOpen].
 */
@Composable
internal fun YouSection(uiState: SettingsUiState, onOpen: (SettingsSheet) -> Unit, onOpenHealth: () -> Unit) {
    val palette = TiopTheme.palette
    TiopProfileCard(
        name = uiState.firstName.orEmpty().ifEmpty { stringResource(R.string.settings_profile_no_name) },
        summary = householdSummary(uiState),
        onClick = { onOpen(SettingsSheet.FirstName) },
    )
    TiopSettingsSection(title = stringResource(R.string.settings_you)) {
        TiopCard {
            TiopSettingsRow(
                label = stringResource(R.string.settings_health),
                icon = DesignR.drawable.ic_heart,
                tileColor = palette.red,
                value = uiState.profile?.let { profileSummary(it) },
                onClick = onOpenHealth,
            )
            TiopSettingsRow(
                label = stringResource(R.string.settings_meals_per_day),
                icon = DesignR.drawable.ic_clock,
                tileColor = palette.amber,
                value = uiState.mealsPerDay?.toString(),
                onClick = { onOpen(SettingsSheet.MealsPerDay) },
            )
            TiopSettingsRow(
                label = stringResource(R.string.settings_household),
                icon = DesignR.drawable.ic_people,
                tileColor = palette.blue,
                value = uiState.householdSize?.toString(),
                onClick = { onOpen(SettingsSheet.Household) },
            )
            TiopSettingsRow(
                label = stringResource(R.string.settings_cuisine),
                icon = DesignR.drawable.ic_bowl,
                tileColor = palette.green,
                value = uiState.baseCuisine?.let { cuisineName(it) },
                last = true,
                onClick = { onOpen(SettingsSheet.Cuisine) },
            )
        }
    }
}

/**
 * Returns the line under the first name, such as « 1 repas par jour · 1 personne · cuisine camerounaise », with the
 * parts already read.
 */
@Composable
private fun householdSummary(uiState: SettingsUiState): String = listOfNotNull(
    uiState.mealsPerDay?.let { pluralStringResource(R.plurals.settings_profile_meals, it, it) },
    uiState.householdSize?.let { pluralStringResource(R.plurals.settings_profile_people, it, it) },
    uiState.baseCuisine?.let { cuisinePhrase(it) },
).joinToString(separator = " · ")

/** Returns the [cuisine] as said in a sentence, such as « cuisine camerounaise ». */
@Composable
private fun cuisinePhrase(cuisine: Cuisine): String = stringResource(
    when (cuisine) {
        Cuisine.Cameroonian -> R.string.settings_profile_cuisine_cameroonian
        Cuisine.WestAfrican -> R.string.settings_profile_cuisine_west_african
        Cuisine.International -> R.string.settings_profile_cuisine_international
    },
)

/** Returns the name of the [cuisine], such as « Camerounaise ». */
@Composable
internal fun cuisineName(cuisine: Cuisine): String = stringResource(
    when (cuisine) {
        Cuisine.Cameroonian -> R.string.cuisine_cameroonian
        Cuisine.WestAfrican -> R.string.cuisine_west_african
        Cuisine.International -> R.string.cuisine_international
    },
)
