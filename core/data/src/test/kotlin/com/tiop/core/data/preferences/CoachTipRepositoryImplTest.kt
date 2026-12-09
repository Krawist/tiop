package com.tiop.core.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.tiop.core.engine.model.CoachTip
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

internal class CoachTipRepositoryImplTest {
    @TempDir
    lateinit var folder: File

    // A DataStore in a file of the test's own folder, closed with the test's scope.
    private fun TestScope.dataStore() = PreferenceDataStoreFactory.create(scope = backgroundScope) {
        File(folder, "user_preferences.preferences_pb")
    }

    @Nested
    inner class Shown {
        @Test
        fun `should have shown no tip at first`() = runTest {
            // given
            val repository = CoachTipRepositoryImpl(dataStore())

            // when
            val shown = repository.shown.first()

            // then
            shown.shouldBeEmpty()
        }
    }

    @Nested
    inner class MarkShown {
        @Test
        fun `should remember every tip shown`() = runTest {
            // given
            val repository = CoachTipRepositoryImpl(dataStore())

            // when
            repository.markShown(CoachTip.Adapt)
            repository.markShown(CoachTip.QuickAdd)

            // then
            repository.shown.first() shouldContainExactlyInAnyOrder listOf(CoachTip.Adapt, CoachTip.QuickAdd)
        }
    }
}
