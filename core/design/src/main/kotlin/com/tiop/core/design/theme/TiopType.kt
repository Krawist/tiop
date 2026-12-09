package com.tiop.core.design.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.tiop.core.design.R

// Outfit and Inter variable fonts (OFL, licences in licenses/): one file each, one instance per weight used.
@OptIn(ExperimentalTextApi::class)
private fun variableFont(resId: Int, weight: FontWeight) = Font(
    resId = resId,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

private val OutfitFontFamily = FontFamily(variableFont(R.font.outfit, FontWeight.SemiBold))

private val InterFontFamily = FontFamily(
    variableFont(R.font.inter, FontWeight.Normal),
    variableFont(R.font.inter, FontWeight.Medium),
    variableFont(R.font.inter, FontWeight.SemiBold),
)

/** Returns an Outfit style of [size] sp on lines of [lineHeight] sp, in the only weight the titles use. */
private fun outfit(size: Int, lineHeight: Int) = TextStyle(
    fontFamily = OutfitFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
)

/** Returns an Inter style of [size] sp on lines of [lineHeight] sp, in [weight]. */
private fun inter(size: Int, lineHeight: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
)

/**
 * Type scale of the design system, read by every screen through [TiopTheme.type]: no screen sets a size or a weight.
 * Outfit for titles, Inter for everything people read.
 */
@Immutable
class TiopType internal constructor() {
    /** The largest title, such as the promise of « Bienvenue ». */
    val display = outfit(size = 34, lineHeight = 40)

    /** The greeting and the first words of Tiop, such as « Bonjour Krawist ». */
    val greeting = outfit(size = 28, lineHeight = 34)

    /** Screen titles, such as « Réglages ». */
    val title = outfit(size = 24, lineHeight = 30)

    /** Titles of sheets. */
    val sheetTitle = outfit(size = 22, lineHeight = 28)

    /** Section titles inside a screen, such as « Ta semaine ». */
    val headline = outfit(size = 20, lineHeight = 26)

    /** The first name on the profile card of Réglages. */
    val profileName = outfit(size = 22, lineHeight = 28)

    /** Titles of the sections of Réglages, above their card, such as « Toi ». */
    val sectionTitle = outfit(size = 17, lineHeight = 22)

    /** Title of the top bar of a screen opened from another. */
    val topBarTitle = outfit(size = 18, lineHeight = 24)

    /** Body text. */
    val body = inter(size = 16, lineHeight = 24)

    /** Label of a list row, a sheet option. */
    val row = inter(size = 15, lineHeight = 22)

    /** Label of a selected sheet option, title of a row with a subtitle. */
    val rowStrong = inter(size = 15, lineHeight = 22, weight = FontWeight.Medium)

    /** Secondary body text, values on the right of a row. */
    val bodySmall = inter(size = 14, lineHeight = 20)

    /** Section labels above a card, field labels, subtitles. */
    val label = inter(size = 13, lineHeight = 18, weight = FontWeight.Medium)

    /** Subtitles of rows and options. */
    val subtitle = inter(size = 13, lineHeight = 18)

    /** The smallest text people must read. */
    val caption = inter(size = 12, lineHeight = 16)

    /** Labels of the bottom bar tabs. */
    val tab = inter(size = 11, lineHeight = 14)

    /** Label of the selected bottom bar tab, beside its icon. */
    val tabSelected = inter(size = 13, lineHeight = 18, weight = FontWeight.SemiBold)

    /** A nutritional figure in a tile, such as « 2 280 » kcal. */
    val figure = outfit(size = 24, lineHeight = 28)

    /** The nutritional figure of a nutrient's sheet. */
    val figureLarge = outfit(size = 32, lineHeight = 36)

    /** Text of a status pill, label of a nutrition tile. */
    val pill = inter(size = 12, lineHeight = 16, weight = FontWeight.Medium)

    /** Value of a nutrient row, such as « 520 mg ». */
    val rowValue = inter(size = 15, lineHeight = 22, weight = FontWeight.SemiBold)

    /** Text of the buttons. */
    val button = inter(size = 16, lineHeight = 20, weight = FontWeight.SemiBold)

    /** Text of the secondary buttons. */
    val buttonSecondary = inter(size = 16, lineHeight = 20, weight = FontWeight.Medium)

    /** The label of the floating cook button, « Allons-y ». */
    val fab = inter(size = 17, lineHeight = 22, weight = FontWeight.SemiBold)

    /** The label of an action tile, such as « Source ». */
    val tileLabel = inter(size = 13, lineHeight = 18, weight = FontWeight.Medium)

    /** The detail under the label of an action tile, such as « YouTube ». */
    val tileDetail = inter(size = 11, lineHeight = 14)
}

/** The Material scale, for the Material components that read it; Tiop's own components read [TiopType]. */
internal fun TiopType.toMaterial() = Typography(
    displaySmall = display,
    headlineSmall = title,
    titleLarge = headline,
    titleMedium = topBarTitle,
    bodyLarge = body,
    bodyMedium = bodySmall,
    bodySmall = caption,
    labelLarge = button,
    labelMedium = label,
    labelSmall = tab,
)
