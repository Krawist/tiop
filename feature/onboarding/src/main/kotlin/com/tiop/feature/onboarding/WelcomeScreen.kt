package com.tiop.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.PrimaryButtonBottomHeight
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopEntrySheet
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.component.TiopSegmentedControl
import com.tiop.core.design.component.TiopTextField
import com.tiop.core.design.mascot.TiopMascot
import com.tiop.core.design.permission.rememberNotificationRequest
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

// « Repas par jour » offers 1, 2 or 3; « Tu cuisines pour » offers 1, 2 or more.
private const val MAX_MEALS_PER_DAY = 3
private const val COUPLE = 2
private const val MORE_INDEX = 2

/** « Bienvenue » with the state of its [viewModel]; [onCompleted] once what the user filled in is saved. */
@Composable
internal fun WelcomeRoute(onCompleted: () -> Unit, viewModel: WelcomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    WelcomeScreen(
        uiState = uiState,
        onFirstNameChange = viewModel::onFirstNameChange,
        onMealsPerDaySelected = viewModel::onMealsPerDaySelected,
        onHouseholdSizeSelected = viewModel::onHouseholdSizeSelected,
        onLargeHouseholdEntered = viewModel::onLargeHouseholdEntered,
        // The notifications are asked last, for the morning question and the suggestion before the meal.
        onStart = rememberNotificationRequest(then = { viewModel.onStart(onSaved = onCompleted) }),
    )
}

/**
 * « Bienvenue »: Tiop introduces itself and asks what it cannot guess, the first name, the meals per day and how many
 * people the user cooks for. « Plus » opens the entry of a larger household.
 */
// One callback per field of the screen.
@Suppress("LongParameterList")
@Composable
internal fun WelcomeScreen(
    uiState: WelcomeUiState,
    onFirstNameChange: (String) -> Unit,
    onMealsPerDaySelected: (Int) -> Unit,
    onHouseholdSizeSelected: (Int) -> Unit,
    onLargeHouseholdEntered: (String) -> Boolean,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var largeHousehold by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TiopSpacing.space5, vertical = TiopSpacing.space6),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space5),
    ) {
        Introduction()
        TiopTextField(
            value = uiState.firstName,
            onValueChange = onFirstNameChange,
            label = stringResource(R.string.onboarding_first_name),
        )
        Field(label = stringResource(R.string.onboarding_meals_per_day)) {
            TiopSegmentedControl(
                options = (1..MAX_MEALS_PER_DAY).map { it.toString() },
                selected = uiState.mealsPerDay - 1,
                onSelect = { onMealsPerDaySelected(it + 1) },
            )
        }
        HouseholdField(
            householdSize = uiState.householdSize,
            onSelect = onHouseholdSizeSelected,
            onMore = { largeHousehold = true },
        )
        Spacer(modifier = Modifier.weight(1f))
        TiopPrimaryButton(
            text = stringResource(R.string.onboarding_start),
            onClick = onStart,
            height = PrimaryButtonBottomHeight,
        )
    }
    if (largeHousehold) {
        val householdError = stringResource(
            R.string.onboarding_household_error,
            WelcomeViewModel.LARGE_HOUSEHOLD.first,
            WelcomeViewModel.LARGE_HOUSEHOLD.last,
        )
        TiopEntrySheet(
            title = stringResource(R.string.onboarding_household),
            initial = uiState.householdSize.takeIf { it > COUPLE }?.toString().orEmpty(),
            onSave = { text -> householdError.takeUnless { onLargeHouseholdEntered(text) } },
            onDismiss = { largeHousehold = false },
            suffix = stringResource(R.string.onboarding_household_unit),
            keyboardType = KeyboardType.Number,
        )
    }
}

/** Draws Tiop, the pot in its identity colour, its greeting and what it does. */
@Composable
private fun Introduction() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = TiopSpacing.space6),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TiopMascot(mood = Mood.Neutral)
        Text(
            text = stringResource(R.string.onboarding_title),
            style = TiopTheme.type.greeting,
            color = TiopTheme.palette.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.onboarding_text),
            style = TiopTheme.type.body,
            color = TiopTheme.inkMuted,
            textAlign = TextAlign.Center,
        )
    }
}

/** Draws « Tu cuisines pour »: one person, two, or « Plus », which calls [onMore] to enter a larger household. */
@Composable
private fun HouseholdField(householdSize: Int, onSelect: (Int) -> Unit, onMore: () -> Unit) {
    Field(label = stringResource(R.string.onboarding_household)) {
        TiopSegmentedControl(
            options = listOf(
                stringResource(R.string.onboarding_household_one),
                COUPLE.toString(),
                if (householdSize > COUPLE) {
                    pluralStringResource(R.plurals.onboarding_household_many, householdSize, householdSize)
                } else {
                    stringResource(R.string.onboarding_household_more)
                },
            ),
            selected = (householdSize - 1).coerceAtMost(MORE_INDEX),
            onSelect = { if (it == MORE_INDEX) onMore() else onSelect(it + 1) },
        )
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

@Preview(heightDp = 844)
@Composable
private fun WelcomeScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            WelcomeScreen(
                uiState = WelcomeUiState(firstName = "Krawist", mealsPerDay = 1, householdSize = 1),
                onFirstNameChange = {},
                onMealsPerDaySelected = {},
                onHouseholdSizeSelected = {},
                onLargeHouseholdEntered = { true },
                onStart = {},
            )
        }
    }
}
