package com.tiop.core.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Colours of the design system, light theme: green on plain white. Screens read them through [TiopTheme.palette], never
 * as raw values.
 *
 * @property surface Background of the screens, plain white.
 * @property surfaceMuted Secondary fills inside a card or on [surface]: inputs, photo placeholders, chips at rest.
 * @property surfaceRaised Cards of the Classic style.
 * @property line Dividers and quiet borders.
 * @property ink Main text.
 * @property inkMuted Secondary text on [surface] and on opaque cards.
 * @property inkMutedOnGlass Secondary text on the backdrop of the Glass style, darker for contrast.
 * @property inkFaint The quietest marks, such as the chevron of a settings row or a footnote.
 * @property tabInk Icons of the bottom bar tabs that are not selected.
 * @property green Tiop's colour: icon, splash, the mascot's body; mood « équilibré » and status Good. Fills only.
 * @property greenStrong Primary buttons and links.
 * @property onGreenStrong Text drawn on [greenStrong].
 * @property greenSoft Background of [green] cards and badges.
 * @property greenInk Text of the [green] colour, on [surface] and on [greenSoft].
 * @property amber Mood « suggestion », the default; status NotEnough.
 * @property amberSoft Background of [amber] cards and badges.
 * @property amberInk Text of the [amber] colour, on [surface] and on [amberSoft].
 * @property red Mood « alerte », status Excess.
 * @property redSoft Background of [red] cards and badges.
 * @property redInk Text of the [red] colour, on [surface] and on [redSoft].
 * @property blue Mood « repos ».
 * @property blueSoft Background of [blue] cards and badges.
 * @property blueInk Text of the [blue] colour, on [surface] and on [blueSoft].
 * @property glass Translucent white fill of the surfaces of the Glass style (42 %).
 * @property glassBorder Hairline border of the surfaces of the Glass style (75 % white).
 * @property glassSelected Fill of a selected item on glass, such as the selected tab (70 % white).
 * @property shadow Colour of the soft shadows under cards and floating surfaces.
 * @property track Empty part of a bar in the Classic style.
 * @property glassTrack Empty part of a bar in the Glass style (60 % white).
 */
@Immutable
data class TiopPalette(
    val surface: Color,
    val surfaceMuted: Color,
    val surfaceRaised: Color,
    val line: Color,
    val ink: Color,
    val inkMuted: Color,
    val inkMutedOnGlass: Color,
    val inkFaint: Color,
    val tabInk: Color,
    val green: Color,
    val greenStrong: Color,
    val onGreenStrong: Color,
    val greenSoft: Color,
    val greenInk: Color,
    val amber: Color,
    val amberSoft: Color,
    val amberInk: Color,
    val red: Color,
    val redSoft: Color,
    val redInk: Color,
    val blue: Color,
    val blueSoft: Color,
    val blueInk: Color,
    val glass: Color,
    val glassBorder: Color,
    val glassSelected: Color,
    val shadow: Color,
    val track: Color,
    val glassTrack: Color,
)

internal val LightPalette = TiopPalette(
    surface = Color(0xFFFFFFFF),
    surfaceMuted = Color(0xFFF4F4F5),
    surfaceRaised = Color(0xFFFFFFFF),
    line = Color(0xFFE4E4E7),
    ink = Color(0xFF18181B),
    inkMuted = Color(0xFF71717A),
    inkMutedOnGlass = Color(0xFF52525B),
    inkFaint = Color(0xFFA1A1AA),
    tabInk = Color(0xFF3F3F46),
    green = Color(0xFF16A34A),
    greenStrong = Color(0xFF15803D),
    onGreenStrong = Color(0xFFFFFFFF),
    greenSoft = Color(0xFFE8F5EC),
    greenInk = Color(0xFF15703A),
    amber = Color(0xFFF59E0B),
    amberSoft = Color(0xFFFEF3DC),
    amberInk = Color(0xFF8A5800),
    red = Color(0xFFEF4444),
    redSoft = Color(0xFFFDE8E8),
    redInk = Color(0xFFB42318),
    blue = Color(0xFF3B82F6),
    blueSoft = Color(0xFFE6F0FE),
    blueInk = Color(0xFF1D5FC4),
    glass = Color(0x6BFFFFFF),
    glassBorder = Color(0xBFFFFFFF),
    glassSelected = Color(0xB3FFFFFF),
    shadow = Color(0xFF18181B),
    track = Color(0xFFEEEEF0),
    glassTrack = Color(0x99FFFFFF),
)
