package com.tiop.core.design.theme

import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassColors
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.EnumSource

internal class TiopThemeTest {
    private val palette = LightPalette

    @Nested
    inner class Accent {
        @ParameterizedTest
        @EnumSource(Mood::class, names = ["Neutral", "Suggestion"])
        fun `should be amber without a mood and for a suggestion`(mood: Mood) {
            // when
            val accent = palette.accent(mood)

            // then
            accent.shouldBeEqualToComparingFields(
                AccentColors(fill = palette.amber, soft = palette.amberSoft, ink = palette.amberInk),
            )
        }

        @Test
        fun `should be green when the week is balanced`() {
            // when
            val accent = palette.accent(Mood.Balanced)

            // then
            accent.shouldBeEqualToComparingFields(
                AccentColors(fill = palette.green, soft = palette.greenSoft, ink = palette.greenInk),
            )
        }

        @Test
        fun `should be red on an alert`() {
            // when
            val accent = palette.accent(Mood.Alert)

            // then
            accent.shouldBeEqualToComparingFields(
                AccentColors(fill = palette.red, soft = palette.redSoft, ink = palette.redInk),
            )
        }

        @Test
        fun `should be blue at rest`() {
            // when
            val accent = palette.accent(Mood.Rest)

            // then
            accent.shouldBeEqualToComparingFields(
                AccentColors(fill = palette.blue, soft = palette.blueSoft, ink = palette.blueInk),
            )
        }
    }

    @Nested
    inner class StatusColorsOf {
        @Test
        fun `should colour a nutrient that is not enough in amber`() {
            // when
            val colors = palette.statusColors(status = NutrientStatus.NotEnough, style = TiopStyle.Classic)

            // then
            colors.shouldBeEqualToComparingFields(
                StatusColors(background = palette.amberSoft, text = palette.amberInk, strong = palette.amber),
            )
        }

        @Test
        fun `should colour a good nutrient in green`() {
            // when
            val colors = palette.statusColors(status = NutrientStatus.Good, style = TiopStyle.Classic)

            // then
            colors.shouldBeEqualToComparingFields(
                StatusColors(background = palette.greenSoft, text = palette.greenInk, strong = palette.green),
            )
        }

        @Test
        fun `should colour a nutrient in excess in red`() {
            // when
            val colors = palette.statusColors(status = NutrientStatus.Excess, style = TiopStyle.Classic)

            // then
            colors.shouldBeEqualToComparingFields(
                StatusColors(background = palette.redSoft, text = palette.redInk, strong = palette.red),
            )
        }

        @ParameterizedTest
        @CsvSource("NotEnough, 0.26", "Good, 0.20", "Excess, 0.18")
        fun `should tint the background with the strong colour on glass`(status: NutrientStatus, alpha: Float) {
            // given
            val classic = palette.statusColors(status = status, style = TiopStyle.Classic)

            // when
            val glass = palette.statusColors(status = status, style = TiopStyle.Glass)

            // then
            glass.shouldBeEqualToComparingFields(classic.copy(background = classic.strong.copy(alpha = alpha)))
        }
    }

    @Nested
    inner class GlassColorsOf {
        @Test
        fun `should give opaque cards with a quiet border in the classic style`() {
            // when
            val colors = palette.glassColors(TiopStyle.Classic)

            // then
            colors.shouldBeEqualToComparingFields(
                GlassColors(
                    background = palette.surface,
                    fill = palette.surfaceRaised,
                    strongFill = palette.surfaceRaised,
                    border = palette.line,
                    shadow = palette.shadow.copy(alpha = 0.35f),
                ),
            )
        }

        @Test
        fun `should give translucent surfaces in the glass style`() {
            // when
            val colors = palette.glassColors(TiopStyle.Glass)

            // then
            colors.shouldBeEqualToComparingFields(
                GlassColors(
                    background = palette.surface,
                    fill = palette.glass,
                    strongFill = palette.glass,
                    border = palette.glassBorder,
                    shadow = palette.shadow,
                ),
            )
        }
    }
}
