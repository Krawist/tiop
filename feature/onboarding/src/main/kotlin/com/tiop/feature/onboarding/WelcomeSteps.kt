package com.tiop.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.tiop.core.design.component.TiopSegmentedControl
import com.tiop.core.design.component.TiopTextField
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Sex

// « Repas par jour » offers 1, 2 or 3; « Tu cuisines pour » offers 1, 2 or more.
private const val MAX_MEALS_PER_DAY = 3
private const val COUPLE = 2
private const val MORE_INDEX = 2

/** Draws the step « Ton prénom ». */
@Composable
internal fun NameStep(state: WelcomeUiState, actions: WelcomeActions) {
    TiopTextField(
        value = state.firstName,
        onValueChange = actions::onFirstNameChange,
        label = stringResource(R.string.onboarding_first_name),
        onDone = { actions.onNext() },
    )
}

/** Draws the step of the meals per day and of the household; « Plus » calls [onMore] to type a larger household. */
@Composable
internal fun MealsStep(state: WelcomeUiState, actions: WelcomeActions, onMore: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4)) {
        Field(label = stringResource(R.string.onboarding_meals_per_day)) {
            TiopSegmentedControl(
                options = (1..MAX_MEALS_PER_DAY).map { it.toString() },
                selected = state.mealsPerDay - 1,
                onSelect = { actions.onMealsPerDaySelected(it + 1) },
            )
        }
        Field(label = stringResource(R.string.onboarding_household)) {
            TiopSegmentedControl(
                options = listOf(
                    stringResource(R.string.onboarding_household_one),
                    COUPLE.toString(),
                    if (state.householdSize > COUPLE) {
                        pluralStringResource(
                            R.plurals.onboarding_household_many,
                            state.householdSize,
                            state.householdSize,
                        )
                    } else {
                        stringResource(R.string.onboarding_household_more)
                    },
                ),
                selected = (state.householdSize - 1).coerceAtMost(MORE_INDEX),
                onSelect = { if (it == MORE_INDEX) onMore() else actions.onHouseholdSizeSelected(it + 1) },
            )
        }
    }
}

/** Draws the step of the body: weight, height, age and sex, two by two, and why Tiop asks. */
@Composable
internal fun BodyStep(state: WelcomeUiState, actions: WelcomeActions) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
        Row(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
            BodyNumber(
                BodyField.Weight,
                state.weight,
                R.string.onboarding_weight,
                R.string.onboarding_kg,
                actions,
                Modifier.weight(1f),
            )
            BodyNumber(
                BodyField.Height,
                state.height,
                R.string.onboarding_height,
                R.string.onboarding_cm,
                actions,
                Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
            BodyNumber(
                BodyField.Age,
                state.age,
                R.string.onboarding_age,
                R.string.onboarding_years,
                actions,
                Modifier.weight(1f),
            )
            Column(modifier = Modifier.weight(1f)) {
                Field(label = stringResource(R.string.onboarding_sex)) {
                    TiopSegmentedControl(
                        options = listOf(
                            stringResource(R.string.onboarding_male),
                            stringResource(R.string.onboarding_female),
                        ),
                        selected = when (state.sex) {
                            Sex.Male -> 0
                            Sex.Female -> 1
                            null -> -1
                        },
                        onSelect = { actions.onSexSelected(if (it == 0) Sex.Male else Sex.Female) },
                    )
                }
            }
        }
        Text(
            text = stringResource(R.string.onboarding_body_note),
            style = TiopTheme.type.subtitle,
            color = TiopTheme.inkMuted,
        )
    }
}

/** Draws one figure of the body: its [label] and its [unit], typed as a number into [field]. */
@Composable
private fun BodyNumber(
    field: BodyField,
    value: String,
    label: Int,
    unit: Int,
    actions: WelcomeActions,
    modifier: Modifier = Modifier,
) {
    TiopTextField(
        value = value,
        onValueChange = { actions.onBodyChange(field, it) },
        label = stringResource(label),
        suffix = stringResource(unit),
        keyboardType = KeyboardType.Decimal,
        modifier = modifier,
    )
}

/** Draws what Tiop now knows of the user: the meals and the household, then the body when given. */
@Composable
internal fun ReadySummary(state: WelcomeUiState) {
    val palette = TiopTheme.palette
    val household = if (state.householdSize == 1) {
        stringResource(R.string.onboarding_summary_alone)
    } else {
        pluralStringResource(R.plurals.onboarding_summary_household, state.householdSize, state.householdSize)
    }
    val body = listOf(
        state.weight to R.string.onboarding_kg,
        state.height to R.string.onboarding_cm,
        state.age to R.string.onboarding_years,
    ).filter { it.first.isNotBlank() }.map { (value, unit) -> "${value.trim()} ${stringResource(unit)}" }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.greenSoft, RoundedCornerShape(TiopRadius.medium))
            .padding(TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space1),
    ) {
        Text(
            text = stringResource(R.string.onboarding_summary_title),
            style = TiopTheme.type.label,
            color = palette.greenInk,
        )
        Text(
            text =
            pluralStringResource(R.plurals.onboarding_summary_meals, state.mealsPerDay, state.mealsPerDay) + " · " +
                household,
            style = TiopTheme.type.bodySmall,
            color = palette.ink,
        )
        if (body.isNotEmpty()) {
            Text(
                text = body.joinToString(" · "),
                style = TiopTheme.type.bodySmall,
                color = palette.ink,
            )
        }
    }
}

/** Draws a field's [label] above its [control]. */
@Composable
private fun Field(label: String, control: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        Text(text = label, style = TiopTheme.type.label, color = TiopTheme.inkMuted)
        control()
    }
}
