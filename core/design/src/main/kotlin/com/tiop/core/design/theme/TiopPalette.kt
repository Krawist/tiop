package com.tiop.core.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Colours of the design system, light theme. Screens read them through [TiopTheme.palette], never as raw values.
 *
 * @property surface Flour: background of the screens.
 * @property surfaceRaised Cards of the Classic style.
 * @property line Dividers and quiet borders.
 * @property ink Main text.
 * @property inkMuted Secondary text on [surface] and on opaque cards.
 * @property inkMutedOnGlass Secondary text on the backdrop of the Glass style, darker for contrast.
 * @property tabInk Labels and icons of the bottom bar tabs that are not selected.
 * @property terracotta Identity colour: icon, splash, the mascot's body. Fills only, never text.
 * @property terracottaStrong Primary buttons and links.
 * @property onTerracottaStrong Text drawn on [terracottaStrong].
 * @property leaf Mood « équilibré », status Good.
 * @property leafSoft Background of [leaf] cards and badges.
 * @property leafInk Text of the [leaf] colour, on [surface] and on [leafSoft].
 * @property plantain Mood « suggestion », the default; status NotEnough.
 * @property plantainSoft Background of [plantain] cards and badges.
 * @property plantainInk Text of the [plantain] colour, on [surface] and on [plantainSoft].
 * @property tomato Mood « alerte », status Excess.
 * @property tomatoSoft Background of [tomato] cards and badges.
 * @property tomatoInk Text of the [tomato] colour, on [surface] and on [tomatoSoft].
 * @property indigo Mood « repos ».
 * @property indigoSoft Background of [indigo] cards and badges.
 * @property indigoInk Text of the [indigo] colour, on [surface] and on [indigoSoft].
 * @property glass Translucent white fill of the surfaces of the Glass style (42 %).
 * @property glassBorder Hairline border of the surfaces of the Glass style (75 % white).
 * @property glassSelected Fill of a selected item on glass, such as the selected tab (70 % white).
 * @property shadow Colour of the soft shadows under floating surfaces.
 * @property track Empty part of a bar in the Classic style.
 * @property glassTrack Empty part of a bar in the Glass style (60 % white).
 */
@Immutable
data class TiopPalette(
    val surface: Color,
    val surfaceRaised: Color,
    val line: Color,
    val ink: Color,
    val inkMuted: Color,
    val inkMutedOnGlass: Color,
    val tabInk: Color,
    val terracotta: Color,
    val terracottaStrong: Color,
    val onTerracottaStrong: Color,
    val leaf: Color,
    val leafSoft: Color,
    val leafInk: Color,
    val plantain: Color,
    val plantainSoft: Color,
    val plantainInk: Color,
    val tomato: Color,
    val tomatoSoft: Color,
    val tomatoInk: Color,
    val indigo: Color,
    val indigoSoft: Color,
    val indigoInk: Color,
    val glass: Color,
    val glassBorder: Color,
    val glassSelected: Color,
    val shadow: Color,
    val track: Color,
    val glassTrack: Color,
)

internal val LightPalette = TiopPalette(
    surface = Color(0xFFFAF6EF),
    surfaceRaised = Color(0xFFFFFFFF),
    line = Color(0xFFE6DDD0),
    ink = Color(0xFF2B2118),
    inkMuted = Color(0xFF6B5D50),
    inkMutedOnGlass = Color(0xFF5A4D41),
    // The mockups' unselected tabs: between ink and inkMuted, readable on glass.
    tabInk = Color(0xFF4A3F35),
    terracotta = Color(0xFFC4622D),
    terracottaStrong = Color(0xFFA84F1E),
    onTerracottaStrong = Color(0xFFFFFFFF),
    leaf = Color(0xFF3F9B4F),
    leafSoft = Color(0xFFE3F2E5),
    leafInk = Color(0xFF2A6E37),
    plantain = Color(0xFFF2A33A),
    plantainSoft = Color(0xFFFCEBD2),
    plantainInk = Color(0xFF8A5A10),
    tomato = Color(0xFFD9483B),
    tomatoSoft = Color(0xFFF9E0DD),
    tomatoInk = Color(0xFFA8332A),
    indigo = Color(0xFF4A55A2),
    indigoSoft = Color(0xFFE4E6F4),
    indigoInk = Color(0xFF3B4588),
    glass = Color(0x6BFFFFFF),
    glassBorder = Color(0xBFFFFFFF),
    glassSelected = Color(0xB3FFFFFF),
    shadow = Color(0xFF2B2118),
    // The bars of the mockups: a beige between flour and line.
    track = Color(0xFFEFE7DA),
    glassTrack = Color(0x99FFFFFF),
)
