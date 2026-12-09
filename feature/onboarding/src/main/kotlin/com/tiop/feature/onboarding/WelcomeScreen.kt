package com.tiop.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.backdrop.DoodleTone
import com.tiop.core.design.backdrop.TiopDoodleBackdrop
import com.tiop.core.design.component.PrimaryButtonBottomHeight
import com.tiop.core.design.component.TiopEntrySheet
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.component.TiopProgressSegments
import com.tiop.core.design.component.TiopTextLink
import com.tiop.core.design.mascot.MascotReaction
import com.tiop.core.design.mascot.TiopMascot
import com.tiop.core.design.mascot.TiopSpeechBubble
import com.tiop.core.design.permission.rememberNotificationRequest
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.Sex

private val BubbleWidth = 300.dp
private const val COUPLE = 2

/** « Bienvenue » with the state of its [viewModel]; [onCompleted] once what the user filled in is saved. */
@Composable
internal fun WelcomeRoute(onCompleted: () -> Unit, viewModel: WelcomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    WelcomeScreen(
        state = uiState,
        actions = viewModel,
        // The notifications are asked last, for the morning question and the suggestion before the meal.
        onStart = rememberNotificationRequest(then = { viewModel.onStart(onSaved = onCompleted) }),
    )
}

/**
 * « Bienvenue », in four steps over a backdrop of the step's colour: Tiop says hello and asks the first name, then the
 * meals and the household, then the body (which the user may skip), and says what it now knows before « C'est
 * parti », which calls [onStart]. Tiop reacts to each step, and Back returns to the step before.
 */
@Composable
internal fun WelcomeScreen(
    state: WelcomeUiState,
    actions: WelcomeActions,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var largeHousehold by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = state.step != WelcomeStep.Name, onBack = actions::onBack)
    Box(modifier = modifier.fillMaxSize()) {
        TiopDoodleBackdrop(
            tone = when (state.step) {
                WelcomeStep.Meals -> DoodleTone.Amber
                WelcomeStep.Body -> DoodleTone.Blue
                WelcomeStep.Name, WelcomeStep.Ready -> DoodleTone.Green
            },
            confetti = state.step == WelcomeStep.Name || state.step == WelcomeStep.Ready,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TiopSpacing.space5, vertical = TiopSpacing.space5),
            verticalArrangement = Arrangement.spacedBy(TiopSpacing.space5),
        ) {
            TopRow(step = state.step, onSkip = { actions.onNext(skip = true) })
            Steps(state = state, actions = actions, onMore = { largeHousehold = true })
            Spacer(modifier = Modifier.weight(1f))
            TiopPrimaryButton(
                text = stringResource(
                    when (state.step) {
                        WelcomeStep.Name -> R.string.onboarding_nice
                        WelcomeStep.Meals, WelcomeStep.Body -> R.string.onboarding_next
                        WelcomeStep.Ready -> R.string.onboarding_start
                    },
                ),
                onClick = { if (state.step == WelcomeStep.Ready) onStart() else actions.onNext() },
                height = PrimaryButtonBottomHeight,
            )
        }
    }
    if (largeHousehold) {
        val householdError = stringResource(
            R.string.onboarding_household_error,
            WelcomeViewModel.LARGE_HOUSEHOLD.first,
            WelcomeViewModel.LARGE_HOUSEHOLD.last,
        )
        TiopEntrySheet(
            title = stringResource(R.string.onboarding_household),
            initial = state.householdSize.takeIf { it > COUPLE }?.toString().orEmpty(),
            onSave = { text -> householdError.takeUnless { actions.onLargeHouseholdEntered(text) } },
            onDismiss = { largeHousehold = false },
            suffix = stringResource(R.string.onboarding_household_unit),
            keyboardType = KeyboardType.Number,
        )
    }
}

/** Draws the [state]'s step: Tiop and what it says, then what the user fills in; each step slides in from its side. */
@Composable
private fun Steps(state: WelcomeUiState, actions: WelcomeActions, onMore: () -> Unit) {
    val motion = TiopTheme.motion
    AnimatedContent(
        targetState = state.step,
        transitionSpec = {
            motion.stepEnter(forward = targetState > initialState) togetherWith
                motion.stepExit(forward = targetState > initialState)
        },
        label = "step",
    ) { step ->
        Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space6)) {
            Hero(step = step, state = state)
            when (step) {
                WelcomeStep.Name -> NameStep(state = state, actions = actions)
                WelcomeStep.Meals -> MealsStep(state = state, actions = actions, onMore = onMore)
                WelcomeStep.Body -> BodyStep(state = state, actions = actions)
                WelcomeStep.Ready -> ReadySummary(state = state)
            }
        }
    }
}

/** Draws the progress through the steps, and « Passer » on the step of the body, which [onSkip] skips. */
@Composable
private fun TopRow(step: WelcomeStep, onSkip: () -> Unit) {
    val description = stringResource(R.string.onboarding_step, step.ordinal + 1, WelcomeStep.entries.size)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TiopProgressSegments(
            count = WelcomeStep.entries.size,
            done = step.ordinal + 1,
            modifier = Modifier.weight(1f).semantics { contentDescription = description },
        )
        if (step ==
            WelcomeStep.Body
        ) {
            TiopTextLink(text = stringResource(R.string.onboarding_skip), alone = false, onClick = onSkip)
        }
    }
}

/** Draws Tiop reacting to the [step], and what it says there, with the user's first name once known. */
@Composable
private fun Hero(step: WelcomeStep, state: WelcomeUiState) {
    val name = state.firstName.trim()
    val (size, reaction) = when (step) {
        WelcomeStep.Name -> 110.dp to MascotReaction.Wave
        WelcomeStep.Meals -> 96.dp to MascotReaction.Cheer
        WelcomeStep.Body -> 96.dp to MascotReaction.Think
        WelcomeStep.Ready -> 120.dp to MascotReaction.Cheer
    }
    val text = when (step) {
        WelcomeStep.Name -> stringResource(R.string.onboarding_hello)
        WelcomeStep.Meals -> if (name.isEmpty()) {
            stringResource(R.string.onboarding_meals_hello)
        } else {
            stringResource(R.string.onboarding_meals_hello_name, name)
        }
        WelcomeStep.Body -> stringResource(R.string.onboarding_body_hello)
        WelcomeStep.Ready -> state.energy?.let { stringResource(R.string.onboarding_ready_energy, it) }
            ?: stringResource(R.string.onboarding_ready_estimate)
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
    ) {
        TiopMascot(mood = Mood.Balanced, size = size, contentDescription = null, reaction = reaction)
        TiopSpeechBubble(text = text, modifier = Modifier.widthIn(max = BubbleWidth))
    }
}

/** Actions that do nothing, for the previews. */
private object PreviewWelcomeActions : WelcomeActions {
    override fun onFirstNameChange(firstName: String) = Unit

    override fun onMealsPerDaySelected(mealsPerDay: Int) = Unit

    override fun onHouseholdSizeSelected(householdSize: Int) = Unit

    override fun onLargeHouseholdEntered(text: String) = true

    override fun onBodyChange(field: BodyField, text: String) = Unit

    override fun onSexSelected(sex: Sex) = Unit

    override fun onNext(skip: Boolean) = Unit

    override fun onBack() = Unit
}

@Preview(heightDp = 844)
@Composable
private fun WelcomeScreenPreview() {
    TiopTheme {
        WelcomeScreen(
            state = WelcomeUiState(step = WelcomeStep.Body, firstName = "Krawist", weight = "72"),
            actions = PreviewWelcomeActions,
            onStart = {},
        )
    }
}
