package com.tiop.core.data.collection

import com.tiop.core.data.database.TiopDatabase
import com.tiop.core.data.database.inMemoryDatabase
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class CollectionRepositoryImplTest {
    private lateinit var database: TiopDatabase
    private lateinit var repository: CollectionRepositoryImpl

    @BeforeEach
    fun setUp() {
        database = inMemoryDatabase()
        repository = CollectionRepositoryImpl(database.collectionDao())
    }

    @AfterEach
    fun tearDown() {
        database.close()
    }

    @Nested
    inner class Place {
        @Test
        fun `should put the dish into the collections chosen and take it out of the others`() = runTest {
            // given
            val quick = repository.create("Rapide")
            val sunday = repository.create("Desserts du dimanche")
            repository.place(dishId = "my-dish-id", collectionIds = setOf(quick))

            // when
            repository.place(dishId = "my-dish-id", collectionIds = setOf(sunday))

            // then
            repository.collections.first().map { it.name to it.dishIds } shouldContainExactly listOf(
                "Desserts du dimanche" to setOf("my-dish-id"),
                "Rapide" to emptySet(),
            )
        }
    }

    @Nested
    inner class Delete {
        @Test
        fun `should delete the collection and its links to the dishes`() = runTest {
            // given
            val quick = repository.create("Rapide")
            repository.place(dishId = "my-dish-id", collectionIds = setOf(quick))

            // when
            repository.delete(quick)

            // then
            repository.collections.first().shouldBeEmpty()
            database.collectionDao().observeDishes().first().shouldBeEmpty()
        }
    }

    @Nested
    inner class Rename {
        @Test
        fun `should rename the collection`() = runTest {
            // given
            val quick = repository.create("Rapide")

            // when
            repository.rename(id = quick, name = " Très rapide ")

            // then
            repository.collections.first().map { it.name } shouldContainExactlyInAnyOrder listOf("Très rapide")
        }
    }
}
