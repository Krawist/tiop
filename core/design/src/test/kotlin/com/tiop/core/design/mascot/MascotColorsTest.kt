package com.tiop.core.design.mascot

import com.tiop.core.design.theme.LightPalette
import com.tiop.core.engine.model.Mood
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class MascotColorsTest {
    private val palette = LightPalette

    @Nested
    inner class MascotColorsOf {
        @Test
        fun `should wear the identity terracotta without a mood`() {
            // when
            val colors = palette.mascotColors(Mood.Neutral)

            // then
            colors shouldBeEqualToComparingFields MascotColors(
                body = palette.terracotta,
                lid = palette.terracottaStrong,
                mouth = palette.ink,
                eyeWhite = palette.surface,
                pupil = palette.ink,
                steam = palette.line,
            )
        }

        @Test
        fun `should draw a flour mouth on the dark body of the alert`() {
            // when
            val colors = palette.mascotColors(Mood.Alert)

            // then
            colors shouldBeEqualToComparingFields MascotColors(
                body = palette.tomato,
                lid = palette.tomatoInk,
                mouth = palette.surface,
                eyeWhite = palette.surface,
                pupil = palette.ink,
                steam = palette.line,
            )
        }

        @Test
        fun `should wear the colour of the balanced week`() {
            // when
            val colors = palette.mascotColors(Mood.Balanced)

            // then
            colors shouldBeEqualToComparingFields MascotColors(
                body = palette.leaf,
                lid = palette.leafInk,
                mouth = palette.ink,
                eyeWhite = palette.surface,
                pupil = palette.ink,
                steam = palette.line,
            )
        }
    }
}
