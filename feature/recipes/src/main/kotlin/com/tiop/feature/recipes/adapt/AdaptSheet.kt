package com.tiop.feature.recipes.adapt

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.data.adapt.AdaptOutcome
import com.tiop.core.design.component.TiopAskField
import com.tiop.core.design.component.TiopBottomSheet
import com.tiop.core.design.component.TiopFilterChip
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.component.TiopSectionLabel
import com.tiop.core.design.component.rememberDictation
import com.tiop.core.design.mascot.LoaderKind
import com.tiop.core.design.mascot.TiopLoader
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.feature.recipes.R

/** The wishes offered as chips, on the recipe page and in the sheet. */
internal val AdaptWishes = listOf(R.string.adapt_quick, R.string.adapt_with_fridge, R.string.adapt_two_days)

/**
 * The sheet « Adapter avec l'IA »: quick wishes, or one typed or said, then what changed and « Voir la recette »,
 * which [onOpenRecipe] opens; [onDismiss] closes it. A [wish] chosen on the recipe page starts at once; `null` lets the
 * user choose.
 */
@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun AdaptSheet(
    wish: String?,
    onOpenRecipe: (String) -> Unit,
    onDismiss: () -> Unit,
    viewModel: AdaptViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(wish) { wish?.let(viewModel::onAdapt) }
    TiopBottomSheet(title = stringResource(R.string.adapt_title), onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
                (AdaptWishes + R.string.adapt_no_chili).forEach { chip ->
                    val text = stringResource(chip)
                    TiopFilterChip(label = text, selected = state.wish == text, onClick = { viewModel.onAdapt(text) })
                }
            }
            TiopAskField(
                value = state.wish,
                onValueChange = viewModel::onWishChange,
                labels = stringResource(R.string.adapt_placeholder) to stringResource(R.string.adapt_dictate),
                onSubmit = { viewModel.onAdapt() },
                onDictate = rememberDictation { viewModel.onAdapt(it) },
            )
            when {
                state.running -> Row(
                    horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TiopLoader(kind = LoaderKind.Thinking)
                    Text(
                        text = stringResource(R.string.adapt_running),
                        style = TiopTheme.type.body,
                        color = TiopTheme.palette.ink,
                    )
                }
                else -> state.outcome?.let { Outcome(outcome = it, onOpenRecipe = onOpenRecipe) }
            }
        }
    }
}

/** Draws how the adaptation ended: what changed with « Voir la recette », a key to add, or that it failed. */
@Composable
private fun Outcome(outcome: AdaptOutcome, onOpenRecipe: (String) -> Unit) {
    when (outcome) {
        is AdaptOutcome.Proposed -> Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
            TiopSectionLabel(text = stringResource(R.string.adapt_changes))
            outcome.changes.forEach {
                Text(text = "· $it", style = TiopTheme.type.bodySmall, color = TiopTheme.palette.ink)
            }
            TiopPrimaryButton(text = stringResource(R.string.adapt_open), onClick = { onOpenRecipe(outcome.dishId) })
        }
        AdaptOutcome.NeedsKey -> Message(R.string.adapt_needs_key)
        AdaptOutcome.Failed -> Message(R.string.adapt_failed)
    }
}

/** Draws one sentence of the sheet, muted. */
@Composable
private fun Message(text: Int) {
    Text(text = stringResource(text), style = TiopTheme.type.bodySmall, color = TiopTheme.inkMuted)
}
