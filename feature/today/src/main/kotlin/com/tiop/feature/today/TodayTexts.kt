package com.tiop.feature.today

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.TagTone
import com.tiop.core.engine.suggest.SuggestionKind
import com.tiop.core.engine.suggest.SuggestionReason
import java.text.NumberFormat
import java.util.Locale

/** Returns the line under a suggested [dish]: its time and « À cuisiner », or that it is a leftover to warm up. */
@Composable
internal fun suggestionMeta(dish: SuggestedDish): String = when (dish.kind) {
    SuggestionKind.Leftover -> stringResource(R.string.today_meta_leftover)
    SuggestionKind.Cook -> dish.minutes?.let {
        stringResource(R.string.today_meta_cook, stringResource(R.string.today_minutes, it))
    } ?: stringResource(R.string.today_to_cook)
}

/**
 * Returns why Tiop suggests a dish for the [reason], with the [daysSinceGreen] it may name. These are the fixed
 * sentences, which a model can write better once a key is set.
 */
@Composable
internal fun reasonSentence(reason: SuggestionReason, daysSinceGreen: Int?): String =
    stringResource(reasonSentenceOf(reason, daysSinceGreen), daysSinceGreen ?: 0)

/**
 * Returns the text of the sentence that says why Tiop suggests a dish for the [reason]; the one of green vegetables
 * names the [daysSinceGreen] when they are known.
 */
@StringRes
internal fun reasonSentenceOf(reason: SuggestionReason, daysSinceGreen: Int?): Int = when (reason) {
    SuggestionReason.Leftover -> R.string.today_reason_leftover
    SuggestionReason.Greens ->
        if (daysSinceGreen != null) R.string.today_reason_greens else R.string.today_reason_greens_none
    SuggestionReason.Protein -> R.string.today_reason_protein
    SuggestionReason.Quick -> R.string.today_reason_quick
    SuggestionReason.Variety -> R.string.today_reason_variety
}

/** Returns the tag of an alternative of [reason], with its tone. */
@Composable
internal fun reasonTag(reason: SuggestionReason): Pair<String, TagTone> = when (reason) {
    SuggestionReason.Leftover -> stringResource(R.string.today_tag_leftover) to TagTone.Indigo
    SuggestionReason.Greens -> stringResource(R.string.today_tag_greens) to TagTone.Leaf
    SuggestionReason.Protein -> stringResource(R.string.today_tag_protein) to TagTone.Leaf
    SuggestionReason.Quick -> stringResource(R.string.today_tag_quick) to TagTone.Plantain
    SuggestionReason.Variety -> stringResource(R.string.today_tag_variety) to TagTone.Indigo
}

/** Returns [portions] as the user reads them, such as « 1,5 portions ». */
@Composable
internal fun portionsText(portions: Double): String {
    val number = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
        maximumFractionDigits = 1
    }.format(portions)
    return pluralStringResource(R.plurals.today_portions, if (portions <= 1.0) 1 else 2, number)
}
