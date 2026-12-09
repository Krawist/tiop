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
        fun `should wear the identity green without a mood`() {
            // when
            val colors = palette.mascotColors(Mood.Neutral)

            // then
            colors shouldBeEqualToComparingFields MascotColors(
                body = palette.green,
                lid = palette.greenStrong,
                mouth = palette.ink,
                eyeWhite = palette.surface,
                pupil = palette.ink,
                steam = palette.line,
            )
        }

        @Test
        fun `should draw a white mouth on the dark body of the alert`() {
            // when
            val colors = palette.mascotColors(Mood.Alert)

            // then
            colors shouldBeEqualToComparingFields MascotColors(
                body = palette.red,
                lid = palette.redInk,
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
                body = palette.green,
                lid = palette.greenInk,
                mouth = palette.ink,
                eyeWhite = palette.surface,
                pupil = palette.ink,
                steam = palette.line,
            )
        }
    }
}
