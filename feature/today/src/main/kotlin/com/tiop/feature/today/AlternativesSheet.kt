package com.tiop.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.tiop.core.design.component.TiopAskField
import com.tiop.core.design.component.TiopBottomSheet
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopTag
import com.tiop.core.design.component.rememberDictation
import com.tiop.core.design.interaction.appear
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.mascot.LoaderKind
import com.tiop.core.design.mascot.TiopLoader
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import kotlinx.coroutines.delay

// How long Tiop thinks before it shows the other dishes.
private const val THINKING_MILLIS = 800L

/**
 * « Autre chose »: the three alternatives, each with its tag, then « Ou dis-moi ce que tu as », typed or dictated,
 * which suggests again. Tiop thinks a moment before showing them, even though they are already known.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AlternativesSheet(state: TodayUiState, actions: TodayActions) {
    TiopBottomSheet(
        title = stringResource(R.string.today_other_title),
        subtitle = stringResource(R.string.today_other_subtitle),
        onDismiss = { actions.onChoosing(false) },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4)) {
            val still = TiopTheme.motion.reduced
            var thinking by remember { mutableStateOf(!still) }
            LaunchedEffect(Unit) {
                delay(THINKING_MILLIS)
                thinking = false
            }
            if (thinking) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TiopLoader(kind = LoaderKind.Thinking, atOnce = true)
                }
            } else {
                state.alternatives.forEachIndexed { index, dish ->
                    AlternativeCard(
                        dish = dish,
                        onChoose = { actions.onChoose(dish) },
                        modifier = Modifier.appear(index),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
                Text(
                    text = stringResource(R.string.today_ask_label),
                    style = TiopTheme.type.label,
                    color = TiopTheme.inkMuted,
                )
                TiopAskField(
                    value = state.ask,
                    onValueChange = actions::onAskChange,
                    labels = stringResource(R.string.today_ask_placeholder) to stringResource(R.string.today_dictate),
                    onSubmit = actions::onAskSubmit,
                    onDictate = rememberDictation { text ->
                        actions.onAskChange(text)
                        actions.onAskSubmit()
                    },
                )
            }
        }
    }
}

/** Draws one alternative [dish], its time and its tag; touching it makes it the dish of the day. */
@Composable
private fun AlternativeCard(dish: SuggestedDish, onChoose: () -> Unit, modifier: Modifier = Modifier) {
    val (tag, tone) = reasonTag(dish.reason)
    TiopCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tiopClickable(role = Role.Button, onClick = onChoose)
                .padding(horizontal = TiopSpacing.space4, vertical = TiopSpacing.space3),
            horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = dish.name, style = TiopTheme.type.rowStrong, color = TiopTheme.palette.ink)
                Text(text = suggestionMeta(dish), style = TiopTheme.type.subtitle, color = TiopTheme.inkMuted)
            }
            TiopTag(text = tag, tone = tone)
        }
    }
}
