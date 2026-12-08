package com.tiop.core.data.share

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.collection.FakeCollectionRepository
import com.tiop.core.data.place.FakePlaceRepository
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.Recipe
import com.tiop.core.sources.share.ShareCodecImpl
import com.tiop.core.sources.share.SharedBundle
import com.tiop.core.sources.share.SharedCollection
import com.tiop.core.sources.share.SharedPlace
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class SharedFilesImplTest {
    private val dishes = FakeDishRepository()
    private val collections = FakeCollectionRepository()
    private val places = FakePlaceRepository()
    private val files =
        SharedFilesImpl(dishes = dishes, collections = collections, places = places, codec = ShareCodecImpl())

    @Nested
    inner class Import {
        @Test
        fun `should import the recipes, collections and places chosen`() = runTest {
            // given
            val bundle = files.read(
                ShareCodecImpl().write(
                    SharedBundle(
                        version = 1,
                        recipes = listOf(recipe("my-dish-id-1"), recipe("my-dish-id-2")),
                        collections = listOf(SharedCollection(name = "Rapide", dishIds = listOf("my-dish-id-1"))),
                        places = listOf(
                            SharedPlace(
                                name = "Chez Mama Rose",
                                latitude = 3.87,
                                longitude = 11.52,
                                opensAt = null,
                                closesAt = null,
                            ),
                        ),
                    ),
                ),
            ).shouldNotBeNull()

            // when
            val added = files.import(
                bundle = bundle,
                dishIds = setOf("my-dish-id-1"),
                collections = setOf("Rapide"),
                places = setOf("Chez Mama Rose"),
            )

            // then
            added shouldBe 3
            dishes.recipes.value.keys shouldContainExactly setOf("my-dish-id-1")
            dishes.recipes.value.getValue("my-dish-id-1").dish.userEdited.shouldBeTrue()
            collections.collections.value.map { it.name to it.dishIds } shouldContainExactly
                listOf("Rapide" to setOf("my-dish-id-1"))
            places.places.first().single().toTry.shouldBeTrue()
        }
    }

    /** Returns the recipe of the dish [id], without lines. */
    private fun recipe(id: String) = Recipe(
        dish = Dish(
            id = id,
            name = "my-name",
            servings = 4,
            prepMinutes = null,
            keepsDays = 1,
            tags = emptySet(),
            area = null,
            category = null,
            bought = false,
            photoUrl = null,
            videoUrl = null,
            userEdited = false,
            userRemoved = false,
        ),
        ingredients = emptyList(),
        steps = emptyList(),
        origins = emptyList(),
    )
}
