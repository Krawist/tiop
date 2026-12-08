package com.tiop.core.data.catalogue

import com.tiop.core.data.database.TiopDatabase
import com.tiop.core.data.database.inMemoryDatabase
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientAlias
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Nutrient
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class IngredientRepositoryImplTest {
    private lateinit var database: TiopDatabase
    private lateinit var repository: IngredientRepositoryImpl

    @BeforeEach
    fun setUp() {
        database = inMemoryDatabase()
        repository = IngredientRepositoryImpl(database.ingredientDao())
    }

    @AfterEach
    fun tearDown() {
        database.close()
    }

    @Nested
    inner class Save {
        @Test
        fun `should give back the ingredient with its known nutrients only`() = runTest {
            // given
            val ingredient = Ingredient(
                id = "my-id",
                name = "Ndolé",
                category = IngredientCategory.LeafyGreen,
                nutrients = mapOf(Nutrient.Energy to 46.0, Nutrient.Protein to 4.1, Nutrient.Iron to 3.2),
                sugars = null,
                addedSugar = false,
                densityGramsPerMl = null,
                pieceGrams = null,
                source = IngredientSource.Fao,
                sourceCode = "my-source-code",
            )

            // when
            repository.save(listOf(ingredient))

            // then
            repository.get("my-id").shouldNotBeNull() shouldBeEqualToComparingFields ingredient
        }

        @Test
        fun `should update an ingredient saved before`() = runTest {
            // given
            val ingredient = Ingredient(
                id = "my-id",
                name = "Sucre",
                category = IngredientCategory.Sweet,
                nutrients = mapOf(Nutrient.Energy to 400.0),
                sugars = 100.0,
                addedSugar = true,
                densityGramsPerMl = 0.85,
                pieceGrams = null,
                source = IngredientSource.Fao,
                sourceCode = "my-source-code",
            )
            repository.save(listOf(ingredient))
            val corrected = ingredient.copy(nutrients = mapOf(Nutrient.Energy to 387.0))

            // when
            repository.save(listOf(corrected))

            // then
            repository.get("my-id").shouldNotBeNull() shouldBeEqualToComparingFields corrected
        }
    }

    @Nested
    inner class Get {
        @Test
        fun `should give nothing for an unknown ingredient`() = runTest {
            // when
            val ingredient = repository.get("my-id")

            // then
            ingredient.shouldBeNull()
        }
    }

    @Nested
    inner class Search {
        @Test
        fun `should find an ingredient by its name or one of its other names`() = runTest {
            // given
            repository.save(
                listOf(
                    Ingredient(
                        id = "my-id-1",
                        name = "Ndolé",
                        category = IngredientCategory.LeafyGreen,
                        nutrients = emptyMap(),
                        sugars = null,
                        addedSugar = false,
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        source = IngredientSource.Fao,
                        sourceCode = "my-source-code-1",
                    ),
                    Ingredient(
                        id = "my-id-2",
                        name = "Tomate",
                        category = IngredientCategory.Vegetable,
                        nutrients = emptyMap(),
                        sugars = null,
                        addedSugar = false,
                        densityGramsPerMl = null,
                        pieceGrams = 120.0,
                        source = IngredientSource.Fao,
                        sourceCode = "my-source-code-2",
                    ),
                ),
            )
            repository.saveAliases(
                listOf(IngredientAlias(name = "Bitter leaf", language = "en", ingredientId = "my-id-1")),
            )

            // when
            val found = repository.search(text = "bitter", limit = 10)

            // then
            found.map { it.id } shouldContainExactly listOf("my-id-1")
        }
    }

    @Nested
    inner class FindByAlias {
        @Test
        fun `should find an ingredient by an other name whatever its case`() = runTest {
            // given
            repository.save(
                listOf(
                    Ingredient(
                        id = "my-id",
                        name = "Ndolé",
                        category = IngredientCategory.LeafyGreen,
                        nutrients = emptyMap(),
                        sugars = null,
                        addedSugar = false,
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        source = IngredientSource.Fao,
                        sourceCode = "my-source-code",
                    ),
                ),
            )
            repository.saveAliases(
                listOf(IngredientAlias(name = "bitter leaf", language = "en", ingredientId = "my-id")),
            )

            // when
            val found = repository.findByAlias(" Bitter Leaf ")

            // then
            found.map { it.id } shouldContainExactly listOf("my-id")
        }

        @Test
        fun `should find nothing for a name that is only part of an other name`() = runTest {
            // when
            val found = repository.findByAlias("bitter")

            // then
            found.shouldBeEmpty()
        }
    }
}
