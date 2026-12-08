package com.tiop.core.design.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.TweenSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class TiopMotionTest {
    @Nested
    inner class Tween {
        @Test
        fun `should last the given duration`() {
            // given
            val motion = TiopMotion(reduced = false)

            // when
            val spec = motion.tween<Float>(duration = TiopMotion.LONG)

            // then
            spec.shouldBeInstanceOf<TweenSpec<Float>>().durationMillis shouldBe TiopMotion.LONG
        }

        @Test
        fun `should snap when the phone asks for no animations`() {
            // given
            val motion = TiopMotion(reduced = true)

            // when
            val spec = motion.tween<Float>(duration = TiopMotion.LONG)

            // then
            spec.shouldBeInstanceOf<SnapSpec<Float>>()
        }
    }

    @Nested
    inner class ScreenEnter {
        @Test
        fun `should slide in`() {
            // given
            val motion = TiopMotion(reduced = false)

            // when
            val transition = motion.screenEnter()

            // then
            transition shouldNotBe EnterTransition.None
        }

        @Test
        fun `should not move when the phone asks for no animations`() {
            // given
            val motion = TiopMotion(reduced = true)

            // when
            val transition = motion.screenEnter()

            // then
            transition shouldBe EnterTransition.None
        }
    }

    @Nested
    inner class ScreenPopExit {
        @Test
        fun `should not move when the phone asks for no animations`() {
            // given
            val motion = TiopMotion(reduced = true)

            // when
            val transition = motion.screenPopExit()

            // then
            transition shouldBe ExitTransition.None
        }
    }
}
