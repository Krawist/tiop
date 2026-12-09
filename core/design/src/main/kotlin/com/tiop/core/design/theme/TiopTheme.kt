package com.tiop.core.design.theme

import android.provider.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassColors
import io.github.krawist.design.glass.GlassTheme

// Opacity of the soft status backgrounds in the Glass style: translucent tints of their strong colour.
private const val GLASS_NOT_ENOUGH_ALPHA = 0.26f
private const val GLASS_GOOD_ALPHA = 0.20f
private const val GLASS_EXCESS_ALPHA = 0.18f

/**
 * Tiop theme, light only for now. Material You dynamic colour is never used: the wallpaper does not change the
 * palette, whose accent follows the mascot's mood instead.
 *
 * @param style How the screens look, chosen by the user: opaque cards in [TiopStyle.Classic], translucent ones over a
 *   coloured backdrop in [TiopStyle.Glass].
 * @param mood The mascot's mood, which gives the screens their accent ([TiopTheme.accent]).
 * @param glassBlur Whether glass surfaces can blur what is behind them on this phone, from `supportsGlassBlur()` at
 *   startup. Without it, the Glass style falls back to opaque tinted surfaces.
 */
@Composable
fun TiopTheme(
    style: TiopStyle = TiopStyle.Classic,
    mood: Mood = Mood.Suggestion,
    glassBlur: Boolean = false,
    content: @Composable () -> Unit,
) {
    val palette = LightPalette
    val colorScheme = remember(palette) {
        lightColorScheme(
            primary = palette.greenStrong,
            onPrimary = palette.onGreenStrong,
            secondary = palette.greenStrong,
            onSecondary = palette.onGreenStrong,
            background = palette.surface,
            onBackground = palette.ink,
            surface = palette.surface,
            onSurface = palette.ink,
            onSurfaceVariant = palette.inkMuted,
            outline = palette.line,
            error = palette.redInk,
        )
    }
    val glassColors = remember(palette, style) { palette.glassColors(style) }
    val accent = remember(palette, mood) { palette.accent(mood) }
    val context = LocalContext.current
    // « Supprimer les animations » sets the animator scale to 0: Tiop then moves nothing.
    val motion = remember(context) {
        TiopMotion(
            reduced =
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f,
        )
    }
    CompositionLocalProvider(
        LocalTiopPalette provides palette,
        LocalTiopMotion provides motion,
        LocalTiopStyle provides style,
        LocalAccent provides accent,
    ) {
        // The Classic style never blurs: its surfaces are opaque.
        GlassTheme(colors = glassColors, blur = glassBlur && style == TiopStyle.Glass) {
            MaterialTheme(colorScheme = colorScheme, typography = TiopTypeScale.toMaterial(), content = content)
        }
    }
}

/** What the screens read from the theme. */
object TiopTheme {
    /** Every colour of the design system. */
    val palette: TiopPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalTiopPalette.current

    /** How the screens look, chosen by the user. */
    val style: TiopStyle
        @Composable
        @ReadOnlyComposable
        get() = LocalTiopStyle.current

    /** The accent of the screens, from the mascot's mood. */
    val accent: AccentColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAccent.current

    /** The durations, easings and transitions of every animation. */
    val motion: TiopMotion
        @Composable
        @ReadOnlyComposable
        get() = LocalTiopMotion.current

    /** The type scale. */
    val type: TiopType
        @Composable
        @ReadOnlyComposable
        get() = TiopTypeScale

    /** Secondary text, darker on the backdrop of the Glass style for contrast. */
    val inkMuted: Color
        @Composable
        @ReadOnlyComposable
        get() = if (style == TiopStyle.Glass) palette.inkMutedOnGlass else palette.inkMuted

    /** The colours of a nutrient [status], the same on every screen whatever the mood. */
    @Composable
    @ReadOnlyComposable
    fun statusColors(status: NutrientStatus): StatusColors = palette.statusColors(status = status, style = style)
}

private val TiopTypeScale = TiopType()

/** How the screens look; Classic outside of a [TiopTheme]. */
val LocalTiopStyle = staticCompositionLocalOf { TiopStyle.Classic }

/** The accent from the mascot's mood; Suggestion's amber outside of a [TiopTheme]. */
val LocalAccent = staticCompositionLocalOf { LightPalette.accent(Mood.Suggestion) }

internal val LocalTiopPalette = staticCompositionLocalOf { LightPalette }

internal val LocalTiopMotion = staticCompositionLocalOf { TiopMotion(reduced = false) }

// The white cards of the Classic style already stand out by their border: their shadow is only a hint.
internal const val CLASSIC_SHADOW_ALPHA = 0.35f

/**
 * Returns the colours of the glass surfaces for [style]: the opaque white cards with a [TiopPalette.line] border of
 * the Classic style, or the translucent white of the Glass style.
 */
internal fun TiopPalette.glassColors(style: TiopStyle): GlassColors = when (style) {
    TiopStyle.Classic -> GlassColors(
        background = surface,
        fill = surfaceRaised,
        strongFill = surfaceRaised,
        border = line,
        shadow = shadow.copy(alpha = CLASSIC_SHADOW_ALPHA),
    )
    TiopStyle.Glass -> GlassColors(
        background = surface,
        fill = glass,
        strongFill = glass,
        border = glassBorder,
        shadow = shadow,
    )
}

/** Returns the accent of [mood]; without a mood, the default amber of a suggestion. */
internal fun TiopPalette.accent(mood: Mood): AccentColors = when (mood) {
    Mood.Balanced -> AccentColors(fill = green, soft = greenSoft, ink = greenInk)
    Mood.Neutral, Mood.Suggestion -> AccentColors(fill = amber, soft = amberSoft, ink = amberInk)
    Mood.Alert -> AccentColors(fill = red, soft = redSoft, ink = redInk)
    Mood.Rest -> AccentColors(fill = blue, soft = blueSoft, ink = blueInk)
}

/**
 * Returns the colours of [status] in [style]: in Glass, the soft background is a translucent tint of the strong one.
 */
internal fun TiopPalette.statusColors(status: NutrientStatus, style: TiopStyle): StatusColors {
    val colors = when (status) {
        NutrientStatus.NotEnough -> StatusColors(background = amberSoft, text = amberInk, strong = amber)
        NutrientStatus.Good -> StatusColors(background = greenSoft, text = greenInk, strong = green)
        NutrientStatus.Excess -> StatusColors(background = redSoft, text = redInk, strong = red)
    }
    val glassAlpha = when (status) {
        NutrientStatus.NotEnough -> GLASS_NOT_ENOUGH_ALPHA
        NutrientStatus.Good -> GLASS_GOOD_ALPHA
        NutrientStatus.Excess -> GLASS_EXCESS_ALPHA
    }
    return when (style) {
        TiopStyle.Classic -> colors
        TiopStyle.Glass -> colors.copy(background = colors.strong.copy(alpha = glassAlpha))
    }
}
