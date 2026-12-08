package com.tiop.feature.recipes.cooking

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopButtonPair
import com.tiop.core.design.component.TiopInfoChip
import com.tiop.core.design.component.TiopProgressSegments
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.component.TiopTimerRing
import com.tiop.core.design.component.clockText
import com.tiop.core.design.mascot.LoaderKind
import com.tiop.core.design.mascot.TiopLoader
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import com.tiop.feature.recipes.R
import io.github.krawist.design.glass.GlassScreen

private val TimerButtonWidth = 200.dp

/** The cooking mode with its view model; [onLeave] goes back, [onFinished] follows the last step. */
@Composable
internal fun CookingRoute(onLeave: () -> Unit, onFinished: () -> Unit, viewModel: CookingViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val leave = {
        viewModel.onLeave()
        onLeave()
    }
    BackHandler(onBack = leave)
    KeepScreenOn()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onScreenHidden() }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onScreenShown() }
    val startTimer = rememberTimerStart(onStart = viewModel::onStartTimer)
    CookingScreen(
        state = state,
        actions = CookingActions(
            onStartTimer = startTimer,
            onPauseTimer = viewModel::onPauseTimer,
            onPrevious = viewModel::onPrevious,
            onNext = viewModel::onNext,
            onFinished = {
                viewModel.onLeave()
                onFinished()
            },
        ),
    )
}

/** Keeps the screen on while the cooking mode shows, so the cook never has to touch it with floury hands. */
@Composable
private fun KeepScreenOn() {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
}

/**
 * Returns what starts the timer: [onStart], after asking once for the notifications that ring it outside the app.
 * The timer starts whatever the answer: refused, it rings on the screen only.
 */
@Composable
private fun rememberTimerStart(onStart: () -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { onStart() }
    return {
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (granted || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            onStart()
        } else {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

/** « Mode cuisson »: one step at a time, with its ingredients, its timer, and the buttons to move between steps. */
@Composable
internal fun CookingScreen(state: CookingUiState?, actions: CookingActions, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().safeDrawingPadding()) {
        when (state) {
            null -> TiopLoader(kind = LoaderKind.Cooking, modifier = Modifier.align(Alignment.Center))
            CookingUiState.Missing -> Text(
                text = stringResource(R.string.cooking_missing),
                style = TiopTheme.type.body,
                color = TiopTheme.inkMuted,
                modifier = Modifier.align(Alignment.Center).padding(TiopSpacing.space5),
            )
            is CookingUiState.Step -> StepContent(state = state, actions = actions)
        }
    }
}

/** Draws the step [state]: where the cook is, what to do, with what, the timer, then the buttons. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepContent(state: CookingUiState.Step, actions: CookingActions) {
    val last = state.step == state.stepCount - 1
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = TiopSpacing.space5, vertical = TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space5),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = state.name,
                    style = TiopTheme.type.bodySmall,
                    color = TiopTheme.inkMuted,
                    maxLines = 1,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Text(
                    text = stringResource(R.string.cooking_step, state.step + 1, state.stepCount),
                    style = TiopTheme.type.label.copy(fontSize = TiopTheme.type.bodySmall.fontSize),
                    color = TiopTheme.palette.ink,
                )
            }
            TiopProgressSegments(count = state.stepCount, done = state.step + 1)
        }
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(TiopSpacing.space5),
        ) {
            Text(
                text = state.text,
                style = TiopTheme.type.greeting,
                color = TiopTheme.palette.ink,
                modifier = Modifier.semantics { heading() },
            )
            if (state.ingredients.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
                    verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
                ) {
                    state.ingredients.forEach { TiopInfoChip(text = it) }
                }
            }
            state.timer?.let { timer ->
                Timer(timer = timer, actions = actions, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            Spacer(modifier = Modifier.weight(1f, fill = false))
        }
        TiopButtonPair(
            primary = stringResource(if (last) R.string.cooking_done else R.string.cooking_next),
            onPrimary = if (last) actions.onFinished else actions.onNext,
            secondary = stringResource(R.string.cooking_previous),
            onSecondary = actions.onPrevious,
            primaryFirst = false,
        )
    }
}

/** Draws the [timer] of the step with the button that starts, pauses or resumes it. */
@Composable
private fun Timer(timer: TimerUi, actions: CookingActions, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
    ) {
        TiopTimerRing(
            remainingSeconds = timer.remainingSeconds,
            totalSeconds = timer.totalSeconds,
            paused = !timer.running,
            totalLabel = stringResource(R.string.cooking_total, clockText(timer.totalSeconds)),
            description = stringResource(R.string.cooking_timer_description, clockText(timer.remainingSeconds)),
        )
        if (timer.remainingSeconds > 0) {
            TiopSecondaryButton(
                text = stringResource(
                    when {
                        timer.running -> R.string.cooking_pause
                        timer.started -> R.string.cooking_resume
                        else -> R.string.cooking_start_timer
                    },
                ),
                onClick = if (timer.running) actions.onPauseTimer else actions.onStartTimer,
                modifier = Modifier.width(TimerButtonWidth),
            )
        }
    }
}

@Preview
@Composable
private fun CookingScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            CookingScreen(
                state = CookingUiState.Step(
                    name = "Spaghettis sautés au thon",
                    stepCount = 5,
                    step = 2,
                    text = "Ajoute le thon égoutté et les épinards. Mélange deux minutes, à feu moyen.",
                    ingredients = listOf("1 boîte de thon", "1 poignée d'épinards"),
                    timer = TimerUi(totalSeconds = 120, remainingSeconds = 84, running = true, started = true),
                ),
                actions = CookingActions(
                    onStartTimer = {},
                    onPauseTimer = {},
                    onPrevious = {},
                    onNext = {},
                    onFinished = {},
                ),
            )
        }
    }
}
