package com.tiop.core.sources.themealdb

import com.tiop.core.engine.source.RawIngredient
import com.tiop.core.engine.source.RawRecipe
import com.tiop.core.engine.source.RecipeSource
import com.tiop.core.sources.http.HttpGetter
import java.io.IOException
import java.net.URLEncoder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject

/**
 * [RecipeSource] of TheMealDB, API v1. The [key] is a setting: the free test key `1` for this personal app, or a
 * supporter key, which TheMealDB asks for before a public store release.
 */
class TheMealDbSource(private val http: HttpGetter, private val key: String = TEST_KEY) : RecipeSource {
    override val id: String = SOURCE_ID

    // The full list comes from the search by first letter: each answer holds the whole meals.
    override fun crawl(): Flow<RawRecipe> = flow {
        LETTERS.forEach { letter ->
            val meals = try {
                meals("search.php?f=$letter")
            } catch (e: IOException) {
                // One letter that fails never stops the crawl.
                System.err.println("TheMealDB: letter $letter skipped (${e.message})")
                emptyList()
            }
            meals.forEach { emit(it) }
        }
    }

    override suspend fun search(text: String): List<RawRecipe> =
        meals("search.php?s=${URLEncoder.encode(text.trim(), Charsets.UTF_8)}")

    override suspend fun fetch(externalId: String): RawRecipe? = meals("lookup.php?i=$externalId").firstOrNull()

    override suspend fun random(): RawRecipe? = meals("random.php").firstOrNull()

    /** Returns the meals TheMealDB answers to [query], read as recipes; none when it answers `"meals": null`. */
    private suspend fun meals(query: String): List<RawRecipe> {
        val answer = Json.parseToJsonElement(http.get("$BASE_URL$key/$query")).jsonObject
        return (answer["meals"] as? JsonArray).orEmpty().map { it.jsonObject.toRecipe() }
    }

    companion object {
        /** Identifier of the source, kept in each recipe's origin. */
        const val SOURCE_ID = "themealdb"

        /** The free key of the API, for development and personal use. */
        const val TEST_KEY = "1"

        private const val BASE_URL = "https://www.themealdb.com/api/json/v1/"

// TheMealDB writes its recipes in English.
        private const val ENGLISH = "en"
        private const val PAGE_URL = "https://www.themealdb.com/meal/"
        private const val ATTRIBUTION = "TheMealDB"
        private const val MAX_INGREDIENTS = 20
        private val LETTERS = 'a'..'z'

        /** Reads this meal of TheMealDB and creates its [RawRecipe]; blank ingredient pairs are skipped. */
        internal fun JsonObject.toRecipe(): RawRecipe {
            val id = text("idMeal").orEmpty()
            return RawRecipe(
                source = SOURCE_ID,
                externalId = id,
                url = text("strSource") ?: "$PAGE_URL$id",
                name = text("strMeal").orEmpty(),
                servings = null,
                totalMinutes = null,
                ingredients = (1..MAX_INGREDIENTS).mapNotNull { index ->
                    val name = text("strIngredient$index")
                    val measure = text("strMeasure$index")
                    name?.let {
                        RawIngredient(text = listOfNotNull(measure, it).joinToString(" "), name = it, measure = measure)
                    }
                },
                steps = steps(text("strInstructions").orEmpty()),
                area = text("strArea"),
                category = text("strCategory"),
                tags = text("strTags")?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet().orEmpty(),
                photoUrl = text("strMealThumb"),
                videoUrl = text("strYoutube"),
                licence = null,
                attribution = ATTRIBUTION,
                revision = null,
                language = ENGLISH,
            )
        }

        /** Returns the text of [field], or `null` when it is missing, null or blank. */
        private fun JsonObject.text(field: String): String? =
            (this[field] as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }

        // The instructions come as one text: its lines are the steps, without the « STEP 1 » headings some meals have.
        private val StepHeading = Regex("""^(step\s*\d+|\d+\.?)$""", RegexOption.IGNORE_CASE)

        /** Splits the [instructions] of a meal into its steps. */
        internal fun steps(instructions: String): List<String> = instructions.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !StepHeading.matches(it) }
    }
}
