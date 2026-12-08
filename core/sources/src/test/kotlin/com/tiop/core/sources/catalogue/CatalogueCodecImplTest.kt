package com.tiop.core.sources.catalogue

import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.DishStep
import com.tiop.core.engine.model.Preparation
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.model.RecipeOrigin
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class CatalogueCodecImplTest {
    private val codec = CatalogueCodecImpl()

    @Nested
    inner class Read {
        @Test
        fun `should read back the catalogue it wrote`() {
            // given
            val catalogue = Catalogue(
                version = 1,
                recipes = listOf(
                    Recipe(
                        dish = Dish(
                            id = "my-id",
                            name = "my-name",
                            servings = 4,
                            prepMinutes = null,
                            keepsDays = 1,
                            tags = setOf("my-tag"),
                            area = "my-area",
                            category = null,
                            bought = false,
                            photoUrl = null,
                            videoUrl = null,
                            userEdited = false,
                            userRemoved = false,
                        ),
                        ingredients = listOf(
                            DishIngredient(
                                ingredientId = "my-ingredient-id",
                                gramsPerPortion = 50.0,
                                preparation = Preparation.Raw,
                                text = "my-text",
                            ),
                        ),
                        steps = listOf(DishStep(text = "my-text", durationSeconds = 600)),
                        origins = listOf(
                            RecipeOrigin(
                                source = "my-source",
                                externalId = "my-external-id",
                                url = "my-url",
                                licence = null,
                                attribution = "my-attribution",
                                revision = null,
                            ),
                        ),
                    ),
                ),
            )

            // when
            val read = codec.read(codec.write(catalogue))

            // then
            read shouldBeEqualToComparingFields catalogue
        }

        @Test
        fun `should ignore the keys it does not know`() {
            // when
            val read = codec.read("""{"version":2,"recipes":[],"my-key":"my-value"}""")

            // then
            read.version shouldBe 2
        }
    }
}
