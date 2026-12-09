package com.tiop.core.data.pantry

import com.tiop.core.data.catalogue.DishRepositoryImpl
import com.tiop.core.data.catalogue.FakeAppLanguage
import com.tiop.core.data.catalogue.IngredientRepositoryImpl
import com.tiop.core.data.database.TiopDatabase
import com.tiop.core.data.database.inMemoryDatabase
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.pantry.PantryItem
import io.kotest.matchers.collections.shouldContainExactly
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class PantryRepositoryImplTest {
    private lateinit var database: TiopDatabase
    private lateinit var repository: PantryRepositoryImpl

    @BeforeEach
    fun setUp() {
        database = inMemoryDatabase()
        repository = PantryRepositoryImpl(database.pantryDao())
    }

    @AfterEach
    fun tearDown() {
        database.close()
    }

    @Nested
    inner class Items {
        @Test
        fun `should list the foods by label`() = runTest {
            // given
            repository.save(
                listOf(
                    PantryItem(ingredientId = "my-ingredient-id-1", label = "Riz", present = true),
                    PantryItem(ingredientId = "my-ingredient-id-2", label = "Œufs", present = false),
                    PantryItem(ingredientId = "my-ingredient-id-3", label = "Oignons", present = true),
                ),
            )

            // when
            val items = repository.items.first()

            // then
            items.map { it.label } shouldContainExactly listOf("Oignons", "Riz", "Œufs")
        }
    }

    @Nested
    inner class SetPresent {
        @Test
        fun `should untick the foods named only`() = runTest {
            // given
            repository.save(
                listOf(
                    PantryItem(ingredientId = "my-ingredient-id-1", label = "Riz", present = true),
                    PantryItem(ingredientId = "my-ingredient-id-2", label = "Thon", present = true),
                ),
            )

            // when
            repository.setPresent(ingredientIds = listOf("my-ingredient-id-1", "my-ingredient-id-3"), present = false)

            // then
            repository.items.first() shouldContainExactly listOf(
                PantryItem(ingredientId = "my-ingredient-id-1", label = "Riz", present = false),
                PantryItem(ingredientId = "my-ingredient-id-2", label = "Thon", present = true),
            )
        }
    }

    @Nested
    inner class UseUp {
        @Test
        fun `should untick the foods the dish uses`() = runTest {
            // given
            // The lines of a dish point at the ingredients of the food table, which must be there.
            IngredientRepositoryImpl(database.ingredientDao()).save(
                listOf(
                    Ingredient(
                        id = "my-ingredient-id-1",
                        name = "my-name",
                        category = IngredientCategory.Starch,
                        nutrients = emptyMap(),
                        sugars = null,
                        addedSugar = false,
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        source = IngredientSource.Fao,
                        sourceCode = null,
                    ),
                ),
            )
            DishRepositoryImpl(database.dishDao(), FakeAppLanguage()).saveRecipe(
                Recipe(
                    dish = Dish(
                        id = "my-dish-id",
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
                    ingredients = listOf(
                        DishIngredient(
                            ingredientId = "my-ingredient-id-1",
                            gramsPerPortion = 100.0,
                            preparation = null,
                            text = "my-text",
                        ),
                    ),
                    steps = emptyList(),
                    origins = emptyList(),
                ),
            )
            repository.save(
                listOf(
                    PantryItem(ingredientId = "my-ingredient-id-1", label = "Riz", present = true),
                    PantryItem(ingredientId = "my-ingredient-id-2", label = "Thon", present = true),
                ),
            )

            // when
            repository.useUp("my-dish-id")

            // then
            repository.items.first() shouldContainExactly listOf(
                PantryItem(ingredientId = "my-ingredient-id-1", label = "Riz", present = false),
                PantryItem(ingredientId = "my-ingredient-id-2", label = "Thon", present = true),
            )
        }
    }
}
