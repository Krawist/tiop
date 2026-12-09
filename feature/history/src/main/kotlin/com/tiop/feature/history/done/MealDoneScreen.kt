package com.tiop.feature.history.done

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.R as DesignR
import com.tiop.core.design.backdrop.DoodleTone
import com.tiop.core.design.backdrop.TiopDoodleBackdrop
import com.tiop.core.design.component.PrimaryButtonBottomHeight
import com.tiop.core.design.component.TagTone
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.component.TiopTag
import com.tiop.core.design.component.TiopTextLink
import com.tiop.core.design.mascot.MascotReaction
import com.tiop.core.design.mascot.TiopMascot
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Mood
import com.tiop.feature.history.R

private val CheerSize = 150.dp

// The mascot sits a little above the middle of the screen.
private const val TOP_SPACE = 0.4f

/** « Bien joué » with its view model; [onOpenDay] opens the summary of the day, [onClose] leaves. */
@Composable
internal fun MealDoneRoute(onOpenDay: () -> Unit, onClose: () -> Unit, viewModel: MealDoneViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MealDoneScreen(state = state, onOpenDay = onOpenDay, onClose = onClose)
}

/**
 * « Bien joué », after a meal is logged: Tiop cheers over the green backdrop and its confetti, says what the meal
 * brings to the week, then « Voir mon bilan du jour » ([onOpenDay]) and « Fermer » ([onClose]).
 */
@Composable
internal fun MealDoneScreen(state: MealDoneUiState, onOpenDay: () -> Unit, onClose: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        TiopDoodleBackdrop(tone = DoodleTone.Green)
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(TiopSpacing.space5),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
        ) {
            Spacer(modifier = Modifier.weight(TOP_SPACE))
            TiopMascot(
                mood = Mood.Balanced,
                size = CheerSize,
                contentDescription = null,
                reaction = MascotReaction.Cheer,
            )
            Text(
                text = state.firstName?.let { stringResource(R.string.meal_done_title_name, it) }
                    ?: stringResource(R.string.meal_done_title),
                style = TiopTheme.type.greeting,
                color = TiopTheme.palette.ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = sentenceOf(state),
                style = TiopTheme.type.body,
                color = TiopTheme.inkMuted,
                textAlign = TextAlign.Center,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
                BalanceTag(
                    good = state.green,
                    goodText = R.string.meal_done_green_good,
                    lowText = R.string.meal_done_green_low,
                )
                BalanceTag(
                    good = state.protein,
                    goodText = R.string.meal_done_protein_good,
                    lowText = R.string.meal_done_protein_low,
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            TiopPrimaryButton(
                text = stringResource(R.string.meal_done_day),
                onClick = onOpenDay,
                height = PrimaryButtonBottomHeight,
            )
            TiopTextLink(text = stringResource(R.string.meal_done_close), alone = false, onClick = onClose)
        }
    }
}

/** Returns what Tiop says of the meal: the dish noted, and the green vegetables of the week when it brings some. */
@Composable
private fun sentenceOf(state: MealDoneUiState): String {
    val dish = state.dishName ?: stringResource(R.string.meal_done_your_meal)
    return if (state.green) {
        pluralStringResource(R.plurals.meal_done_week_green, state.weekGreen, dish, state.weekGreen)
    } else {
        stringResource(R.string.meal_done_noted, dish)
    }
}

/** Draws whether the meal brings something, green with a check when [good], amber with an arrow when not. */
@Composable
private fun BalanceTag(good: Boolean, goodText: Int, lowText: Int) {
    TiopTag(
        text = stringResource(if (good) goodText else lowText),
        tone = if (good) TagTone.Green else TagTone.Amber,
        icon = if (good) DesignR.drawable.ic_status_good else DesignR.drawable.ic_status_not_enough,
    )
}

@Preview(heightDp = 844)
@Composable
private fun MealDoneScreenPreview() {
    TiopTheme {
        MealDoneScreen(
            state = MealDoneUiState(firstName = "Krawist", dishName = "Ndolé et plantain", green = true, weekGreen = 4),
            onOpenDay = {},
            onClose = {},
        )
    }
}
