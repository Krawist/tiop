package com.tiop.feature.today

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.TagTone
import com.tiop.core.design.component.priceText
import com.tiop.core.engine.suggest.SuggestionKind
import com.tiop.core.engine.suggest.SuggestionReason
import java.text.NumberFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Returns the line under a suggested [dish]: its time and « À cuisiner », that it is a leftover to warm up, or that it
 * is to buy for about its last price.
 */
@Composable
internal fun suggestionMeta(dish: SuggestedDish): String = when (dish.kind) {
    SuggestionKind.Leftover -> stringResource(R.string.today_meta_leftover)
    SuggestionKind.Cook -> dish.minutes?.let {
        stringResource(R.string.today_meta_cook, stringResource(R.string.today_minutes, it))
    } ?: stringResource(R.string.today_to_cook)
    SuggestionKind.Buy -> dish.buy?.let { stringResource(R.string.today_meta_buy, priceText(it.priceFcfa)) }
        ?: stringResource(R.string.today_to_buy)
}

/**
 * Returns what « C'était quoi ? » says of the expense of [question], such as « 2 500 FCFA chez Mama Rose, hier à
 * 13:10. ».
 */
@Composable
internal fun questionText(question: ExpenseQuestion, today: LocalDate): String {
    val locale = LocalConfiguration.current.locales[0]
    val spent = question.spentAt.atZone(ZoneId.systemDefault())
    val time = spent.format(DateTimeFormatter.ofPattern("HH:mm", locale))
    val day = spent.toLocalDate()
    val whenText = when (day) {
        today -> stringResource(R.string.today_when_today, time)
        today.minusDays(1) -> stringResource(R.string.today_when_yesterday, time)
        else -> stringResource(R.string.today_when_day, spent.format(DateTimeFormatter.ofPattern("EEEE", locale)), time)
    }
    val amount = priceText(question.amountFcfa)
    return question.merchant?.let { stringResource(R.string.today_question_text, amount, it, whenText) }
        ?: stringResource(R.string.today_question_text_no_place, amount, whenText)
}

/**
 * Returns what « Aujourd'hui » says of the [buy] place under its name, such as « Ouvert jusqu'à 22:00 · noté 4 fois ».
 */
@Composable
internal fun buyPlaceDetail(buy: BuyPlace): String {
    val visits = pluralStringResource(R.plurals.today_place_visits, buy.visits, buy.visits)
    return buy.place.closesAt?.let {
        val hour = it.format(DateTimeFormatter.ofPattern("HH:mm", LocalConfiguration.current.locales[0]))
        stringResource(R.string.today_meta_join, stringResource(R.string.today_place_open_until, hour), visits)
    } ?: visits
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
