package com.tiop.feature.recipes.importing

import com.tiop.core.data.importing.AiProvider
import com.tiop.core.data.importing.ImportOutcome
import com.tiop.core.data.importing.ImportStep
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldNotBeNull
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class ImportWorkTest {
    @Nested
    inner class OutcomeOf {
        @Test
        fun `should read back the outcome and the steps of an import`() {
            // given
            val output = ImportWork.outputOf(
                outcome = ImportOutcome.NeedsKey(AiProvider.Gemini),
                steps = listOf("Found"),
            )

            // when
            val outcome = ImportWork.outcomeOf(output)

            // then
            outcome.shouldNotBeNull() shouldBeEqualToComparingFields ImportOutcome.NeedsKey(AiProvider.Gemini)
            ImportWork.stepsOf(output) shouldContainExactly listOf(ImportStep.Found)
        }
    }
}
