package com.tiop.core.data.catalogue

import com.tiop.core.data.catalogue.FakeAppLanguage
import com.tiop.core.data.database.TiopDatabase
import com.tiop.core.data.database.inMemoryDatabase
import com.tiop.core.data.meal.MealRepositoryImpl
import com.tiop.core.engine.meal.MealLog
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.DishStep
import com.tiop.core.engine.model.DishSummary
import com.tiop.core.engine.model.DishTags
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.PhotoCredit
import com.tiop.core.engine.model.Preparation
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.model.RecipeOrigin
import com.tiop.core.engine.model.RecipeText
import com.tiop.core.engine.text.inLanguage
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class DishRepositoryImplTest {
    private lateinit var database: TiopDatabase
    private lateinit var repository: DishRepositoryImpl

    @BeforeEach
    fun setUp() {
        database = inMemoryDatabase()
        repository = DishRepositoryImpl(database.dishDao(), FakeAppLanguage())
    }

    @AfterEach
    fun tearDown() {
        database.close()
    }

    @Nested
    inner class SaveRecipe {
        @Test
        fun `should give back the recipe with its lines in order, its steps and its origins`() = runTest {
            // given
            IngredientRepositoryImpl(database.ingredientDao()).save(
                listOf(
                    Ingredient(
                        id = "my-ingredient-id",
                        name = "Thon",
                        category = IngredientCategory.Fish,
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
            val recipe = Recipe(
                dish = Dish(
                    id = "my-dish-id",
                    name = "Spaghettis sautés au thon",
                    servings = 2,
                    prepMinutes = 20,
                    keepsDays = 1,
                    tags = setOf("Rapide", "Poisson"),
                    area = "my-area",
                    category = "my-category",
                    bought = false,
                    photoUrl = "my-photo-url",
                    videoUrl = null,
                    userEdited = false,
                    userRemoved = false,
                ),
                ingredients = listOf(
                    DishIngredient(
                        ingredientId = "my-ingredient-id",
                        gramsPerPortion = 80.0,
                        preparation = Preparation.Cooked,
                        text = "1 boîte de thon",
                    ),
                    DishIngredient(ingredientId = null, gramsPerPortion = null, preparation = null, text = "my-text"),
                ),
                steps = listOf(DishStep(text = "my-text-1", durationSeconds = 600)),
                origins = listOf(
                    RecipeOrigin(
                        source = "themealdb",
                        externalId = "my-external-id",
                        url = "my-url",
                        licence = null,
                        attribution = "my-attribution",
                        revision = null,
                    ),
                ),
            )

            // when
            repository.saveRecipe(recipe)

            // then
            repository.getRecipe("my-dish-id").shouldNotBeNull() shouldBeEqualToComparingFields recipe
        }

        @Test
        fun `should give back the author and the licence of the photo`() = runTest {
            // given
            val credit = PhotoCredit(author = "my-author", licence = "CC BY-SA 4.0", url = "my-url")
            val recipe = Recipe(
                dish = Dish(
                    id = "my-dish-id",
                    name = "Injera",
                    servings = 4,
                    prepMinutes = null,
                    keepsDays = 1,
                    tags = emptySet(),
                    area = null,
                    category = null,
                    bought = false,
                    photoUrl = "my-photo-url",
                    videoUrl = null,
                    userEdited = false,
                    userRemoved = false,
                    photoCredit = credit,
                ),
                ingredients = emptyList(),
                steps = emptyList(),
                origins = emptyList(),
            )

            // when
            repository.saveRecipe(recipe)

            // then
            repository.getRecipe("my-dish-id").shouldNotBeNull().dish.photoCredit.shouldNotBeNull()
                .shouldBeEqualToComparingFields(credit)
        }

        @Test
        fun `should give back the recipe in the language of the phone`() = runTest {
            // given
            val recipe = Recipe(
                dish = Dish(
                    id = "my-dish-id",
                    name = "Chicken DG",
                    servings = 4,
                    prepMinutes = 60,
                    keepsDays = 2,
                    tags = emptySet(),
                    area = null,
                    category = null,
                    bought = false,
                    photoUrl = null,
                    videoUrl = null,
                    userEdited = false,
                    userRemoved = false,
                    language = "en",
                ),
                ingredients = listOf(
                    DishIngredient(ingredientId = null, gramsPerPortion = null, preparation = null, text = "1 chicken"),
                ),
                steps = listOf(DishStep(text = "Brown the chicken.", durationSeconds = null)),
                origins = emptyList(),
                texts = listOf(
                    RecipeText(
                        language = "fr",
                        name = "Poulet DG",
                        lines = listOf("1 poulet"),
                        steps = listOf("Fais dorer le poulet."),
                    ),
                ),
            )

            // when
            repository.saveRecipe(recipe)

            // then
            repository.getRecipe("my-dish-id").shouldNotBeNull() shouldBeEqualToComparingFields recipe.inLanguage("fr")
        }

        @Test
        fun `should keep the recipe in its own language once saved again in the language of the phone`() = runTest {
            // given
            val recipe = Recipe(
                dish = Dish(
                    id = "my-dish-id",
                    name = "Chicken DG",
                    servings = 4,
                    prepMinutes = 60,
                    keepsDays = 2,
                    tags = emptySet(),
                    area = null,
                    category = null,
                    bought = false,
                    photoUrl = null,
                    videoUrl = null,
                    userEdited = false,
                    userRemoved = false,
                    language = "en",
                ),
                ingredients = listOf(
                    DishIngredient(ingredientId = null, gramsPerPortion = null, preparation = null, text = "1 chicken"),
                ),
                steps = listOf(DishStep(text = "Brown the chicken.", durationSeconds = null)),
                origins = emptyList(),
                texts = listOf(
                    RecipeText(
                        language = "fr",
                        name = "Poulet DG",
                        lines = listOf("1 poulet"),
                        steps = listOf("Fais dorer le poulet."),
                    ),
                ),
            )
            repository.saveRecipe(recipe)

            // when
            repository.saveRecipe(repository.getRecipe("my-dish-id").shouldNotBeNull())

            // then
            DishRepositoryImpl(database.dishDao(), FakeAppLanguage("en")).getRecipe("my-dish-id").shouldNotBeNull()
                .shouldBeEqualToComparingFields(recipe)
        }

        @Test
        fun `should replace the steps the dish had`() = runTest {
            // given
            val recipe = Recipe(
                dish = Dish(
                    id = "my-dish-id",
                    name = "Omelette",
                    servings = 1,
                    prepMinutes = 10,
                    keepsDays = 0,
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
                steps = listOf(DishStep(text = "my-text-1", durationSeconds = null)),
                origins = emptyList(),
            )
            repository.saveRecipe(recipe)

            // when
            repository.saveRecipe(recipe.copy(steps = listOf(DishStep(text = "my-text-2", durationSeconds = null))))

            // then
            repository.getRecipe("my-dish-id").shouldNotBeNull().steps shouldContainExactly listOf(
                DishStep(text = "my-text-2", durationSeconds = null),
            )
        }
    }

    @Nested
    inner class Summaries {
        @Test
        fun `should give each dish not removed with its source and its lines`() = runTest {
            // given
            val kept = Recipe(
                dish = Dish(
                    id = "my-dish-id-1",
                    name = "Eru",
                    servings = 4,
                    prepMinutes = 75,
                    keepsDays = 2,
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
                    DishIngredient(ingredientId = null, gramsPerPortion = null, preparation = null, text = "my-text"),
                ),
                steps = emptyList(),
                origins = listOf(
                    RecipeOrigin(
                        source = "my-source-1",
                        externalId = "my-external-id-1",
                        url = "my-url-1",
                        licence = null,
                        attribution = "my-attribution-1",
                        revision = null,
                    ),
                    RecipeOrigin(
                        source = "my-source-2",
                        externalId = "my-external-id-2",
                        url = "my-url-2",
                        licence = null,
                        attribution = "my-attribution-2",
                        revision = null,
                    ),
                ),
            )
            repository.saveRecipe(kept)
            repository.saveRecipe(
                kept.copy(dish = kept.dish.copy(id = "my-dish-id-2", name = "Ndolé"), origins = emptyList()),
            )
            repository.remove("my-dish-id-2")

            // when
            val summaries = repository.summaries.first()

            // then
            summaries.single() shouldBeEqualToComparingFields DishSummary(
                dish = kept.dish,
                source = "my-source-1",
                ingredients = kept.ingredients,
            )
        }

        @Test
        fun `should name each dish in the language of the phone and keep its other name for the search`() = runTest {
            // given
            repository.saveRecipe(
                Recipe(
                    dish = Dish(
                        id = "my-dish-id",
                        name = "Chicken DG",
                        servings = 4,
                        prepMinutes = 60,
                        keepsDays = 2,
                        tags = emptySet(),
                        area = null,
                        category = null,
                        bought = false,
                        photoUrl = null,
                        videoUrl = null,
                        userEdited = false,
                        userRemoved = false,
                        language = "en",
                    ),
                    ingredients = listOf(
                        DishIngredient(
                            ingredientId = null,
                            gramsPerPortion = null,
                            preparation = null,
                            text = "1 chicken",
                        ),
                    ),
                    steps = listOf(DishStep(text = "Brown the chicken.", durationSeconds = null)),
                    origins = emptyList(),
                    texts = listOf(
                        RecipeText(
                            language = "fr",
                            name = "Poulet DG",
                            lines = listOf("1 poulet"),
                            steps = listOf("Fais dorer le poulet."),
                        ),
                    ),
                ),
            )

            // when
            val summary = repository.summaries.first().single()

            // then
            summary.dish.name shouldBe "Poulet DG"
            summary.otherNames shouldContainExactly listOf("Chicken DG")
        }
    }

    @Nested
    inner class Keep {
        @Test
        fun `should make a recipe discovered a dish of the catalogue`() = runTest {
            // given
            repository.saveRecipe(
                Recipe(
                    dish = Dish(
                        id = "my-dish-id",
                        name = "Teriyaki Chicken",
                        servings = 4,
                        prepMinutes = 30,
                        keepsDays = 2,
                        tags = setOf("my-tag", DishTags.DISCOVERED),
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
                ),
            )

            // when
            repository.keep("my-dish-id")

            // then
            repository.summaries.first().single().dish.tags shouldContainExactly setOf("my-tag")
            repository.discovered.first().shouldBeEmpty()
        }
    }

    @Nested
    inner class Retire {
        @Test
        fun `should delete the dishes no meal uses`() = runTest {
            // given
            listOf("my-dish-id-1", "my-dish-id-2").forEach { id ->
                repository.saveRecipe(
                    Recipe(
                        dish = Dish(
                            id = id,
                            name = id,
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
                    ),
                )
            }
            MealRepositoryImpl(database.mealDao()).save(
                MealLog(
                    id = "my-meal-id",
                    dishId = "my-dish-id-2",
                    eatenAt = Instant.parse("2026-12-08T12:00:00Z"),
                    portions = 1.0,
                    origin = MealOrigin.Cooked,
                    cookedBy = null,
                    placeId = null,
                    priceFcfa = null,
                    photoUri = null,
                    healthRecordId = "my-health-record-id",
                    healthSentAt = null,
                ),
            )

            // when
            repository.retire(listOf("my-dish-id-1", "my-dish-id-2"))

            // then
            repository.dishes.first().map { it.id } shouldContainExactly listOf("my-dish-id-2")
        }
    }

    @Nested
    inner class Remove {
        @Test
        fun `should hide the dish from the catalogue`() = runTest {
            // given
            repository.saveRecipe(
                Recipe(
                    dish = Dish(
                        id = "my-dish-id",
                        name = "Ndolé",
                        servings = 4,
                        prepMinutes = 90,
                        keepsDays = 2,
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
                ),
            )

            // when
            repository.remove("my-dish-id")

            // then
            repository.dishes.first().shouldBeEmpty()
        }
    }

    @Nested
    inner class HasAllIngredients {
        @Test
        fun `should say no when a line is not matched`() = runTest {
            // given
            repository.saveRecipe(
                Recipe(
                    dish = Dish(
                        id = "my-dish-id",
                        name = "Eru",
                        servings = 4,
                        prepMinutes = 75,
                        keepsDays = 2,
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
                            ingredientId = null,
                            gramsPerPortion = null,
                            preparation = null,
                            text = "my-text",
                        ),
                    ),
                    steps = emptyList(),
                    origins = emptyList(),
                ),
            )

            // when
            val complete = repository.hasAllIngredients("my-dish-id")

            // then
            complete.shouldBeFalse()
        }

        @Test
        fun `should say yes for a dish without lines`() = runTest {
            // when
            val complete = repository.hasAllIngredients("my-dish-id")

            // then
            complete.shouldBeTrue()
        }
    }
}
