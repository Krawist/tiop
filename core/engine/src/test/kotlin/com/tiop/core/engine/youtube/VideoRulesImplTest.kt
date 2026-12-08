package com.tiop.core.engine.youtube

import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import java.time.Instant
import org.junit.jupiter.api.Nested
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

internal class VideoRulesImplTest {
    private val rules = VideoRulesImpl()

    @Nested
    inner class IsLikelyRecipe {
        @ParameterizedTest
        @ValueSource(strings = ["Recette du ndolé facile", "How to make Jollof Rice", "Poulet DG : la vraie recette"])
        fun `should keep a recipe video`(title: String) {
            // when
            val kept = rules.isLikelyRecipe(video(title = title, description = ""))

            // then
            kept.shouldBeTrue()
        }

        @ParameterizedTest
        @ValueSource(
            strings = ["LIVE : on cuisine ensemble", "Mon vlog à Douala", "Q&A : vos questions sur la recette"],
        )
        fun `should drop a vlog, a live or questions`(title: String) {
            // when
            val kept = rules.isLikelyRecipe(video(title = title, description = "Ma recette de poulet"))

            // then
            kept.shouldBeFalse()
        }

        @ParameterizedTest
        @ValueSource(strings = ["Ma journée", "Unboxing de mon nouveau mixeur"])
        fun `should drop a video with no word of cooking`(title: String) {
            // when
            val kept = rules.isLikelyRecipe(video(title = title, description = "Abonnez-vous !"))

            // then
            kept.shouldBeFalse()
        }
    }

    /** Returns a video of [title] and [description]. */
    private fun video(title: String, description: String) = YouTubeVideo(
        id = "my-id",
        channelId = "my-channel-id",
        title = title,
        description = description,
        publishedAt = Instant.parse("2026-12-08T12:00:00Z"),
        thumbnailUrl = null,
    )
}
