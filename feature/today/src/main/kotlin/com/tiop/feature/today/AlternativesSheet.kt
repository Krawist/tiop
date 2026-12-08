package com.tiop.feature.today

import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.tiop.core.design.component.TiopAskField
import com.tiop.core.design.component.TiopBottomSheet
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopTag
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme

/**
 * « Autre chose »: the three alternatives, each with its tag, then « Ou dis-moi ce que tu as », typed or dictated,
 * which suggests again.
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
            state.alternatives.forEach { dish -> AlternativeCard(dish = dish, onChoose = { actions.onChoose(dish) }) }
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
private fun AlternativeCard(dish: SuggestedDish, onChoose: () -> Unit) {
    val (tag, tone) = reasonTag(dish.reason)
    TiopCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onChoose)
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

/**
 * Returns what starts the dictation, which gives the words heard to [onHeard]; `null` on a phone that cannot
 * recognize speech.
 */
@Composable
private fun rememberDictation(onHeard: (String) -> Unit): (() -> Unit)? {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let(onHeard)
    }
    return if (SpeechRecognizer.isRecognitionAvailable(context)) {
        {
            launcher.launch(
                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM),
            )
        }
    } else {
        null
    }
}
