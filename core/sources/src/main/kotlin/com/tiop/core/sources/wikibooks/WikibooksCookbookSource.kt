package com.tiop.core.sources.wikibooks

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
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

/**
 * [RecipeSource] of the Wikibooks Cookbook, through the MediaWiki API: the recipes of each country under « African
 * recipes », Cameroonian ones included, and the « Recipes with metric units » of the rest of the world. Every recipe
 * keeps its page, its revision and the attribution CC BY-SA 4.0 asks for. A page whose sections cannot be found is
 * reported to [onSkip] and left out.
 */
class WikibooksCookbookSource(
    private val http: HttpGetter,
    private val onSkip: (title: String, reason: String) -> Unit = { _, _ -> },
) : RecipeSource {
    override val id: String = SOURCE_ID

    override fun crawl(): Flow<RawRecipe> = flow {
        val seen = mutableSetOf<String>()
        areaCategories().forEach { (category, area) ->
            val titles = members(category).filterNot { it in seen }
            seen += titles
            titles.chunked(PAGES_PER_REQUEST).forEach { batch -> pages(batch, area).forEach { emit(it) } }
        }
    }

    override suspend fun search(text: String): List<RawRecipe> {
        val answer =
            api("list=search&srnamespace=$COOKBOOK_NAMESPACE&srlimit=$SEARCH_LIMIT&srsearch=${encode(text.trim())}")
        val titles = answer.query("search").map { it.jsonObject.text("title").orEmpty() }
        return if (titles.isEmpty()) emptyList() else pages(titles, area = null)
    }

    override suspend fun fetch(externalId: String): RawRecipe? = pages(listOf(externalId), area = null).firstOrNull()

    override suspend fun random(): RawRecipe? = randomRecipe(tries = RANDOM_TRIES)

    /**
     * Returns the recipe of a random Cookbook page. A page may be an ingredient or a technique rather than a recipe:
     * up to [tries] pages are read until one is a recipe.
     */
    private suspend fun randomRecipe(tries: Int): RawRecipe? = if (tries == 0) {
        null
    } else {
        val page = api("list=random&rnnamespace=$COOKBOOK_NAMESPACE&rnlimit=1").query("random").firstOrNull()
        page?.jsonObject?.text("title")?.let { fetch(it) } ?: randomRecipe(tries - 1)
    }

    /**
     * Returns the categories to read, each with the area of its recipes: the African countries, the other African
     * recipes, then the rest of the world.
     */
    private suspend fun areaCategories(): List<Pair<String, String?>> {
        val countries = members(AFRICAN_RECIPES, namespace = CATEGORY_NAMESPACE)
            .map { it to it.removePrefix("Category:").removeSuffix(" recipes") }
        return countries + (AFRICAN_RECIPES to AFRICAN) + (METRIC_RECIPES to null)
    }

    /** Returns the titles of the pages of [category] in [namespace], reading every continuation. */
    private suspend fun members(category: String, namespace: Int = COOKBOOK_NAMESPACE): List<String> {
        val titles = mutableListOf<String>()
        var next: String? = ""
        while (next != null) {
            val continuation = next.takeIf { it.isNotEmpty() }?.let { "&cmcontinue=${encode(it)}" }.orEmpty()
            val answer = try {
                api("list=categorymembers&cmtitle=${encode(category)}&cmnamespace=$namespace&cmlimit=max$continuation")
            } catch (e: IOException) {
                onSkip(category, "category cannot be read: ${e.message}")
                null
            }
            titles += answer?.query("categorymembers")?.map { it.jsonObject.text("title").orEmpty() }.orEmpty()
            next = (answer?.get("continue") as? JsonObject)?.text("cmcontinue")
        }
        return titles
    }

    /** Returns the recipes of the pages [titles], read in one request, with their [area]; the others are reported. */
    private suspend fun pages(titles: List<String>, area: String?): List<RawRecipe> {
        val answer = try {
            api("prop=revisions&rvprop=content%7Cids&rvslots=main&titles=${encode(titles.joinToString("|"))}")
        } catch (e: IOException) {
            titles.forEach { onSkip(it, "page cannot be read: ${e.message}") }
            null
        }
        return answer?.query("pages").orEmpty().mapNotNull { page -> page.jsonObject.toRecipe(area) }
    }

    /** Reads this page of the API and creates its recipe, or reports it and returns `null` when it is not one. */
    private fun JsonObject.toRecipe(area: String?): RawRecipe? {
        val title = text("title").orEmpty()
        val revision = (this["revisions"] as? JsonArray)?.firstOrNull()?.jsonObject
        val wikitext = revision?.get("slots")?.jsonObject?.get("main")?.jsonObject?.text("content")
        val parsed = wikitext?.let(::parseWikitextRecipe)
        if (parsed == null) onSkip(title, "no ingredients or no procedure")
        return parsed?.let {
            RawRecipe(
                source = SOURCE_ID,
                externalId = title,
                url = PAGE_URL + title.replace(' ', '_'),
                name = recipeName(title),
                servings = it.servings,
                totalMinutes = it.totalMinutes,
                ingredients = it.ingredients.map { line -> RawIngredient(text = line, name = null, measure = null) },
                steps = it.steps,
                area = area,
                category = null,
                tags = emptySet(),
                photoUrl = it.imageFile?.let { file -> FILE_URL + file.replace(' ', '_') },
                videoUrl = null,
                licence = LICENCE,
                attribution = ATTRIBUTION,
                revision = revision.text("revid"),
                language = ENGLISH,
            )
        }
    }

    /** Calls the MediaWiki API with the [query] and returns its answer. */
    private suspend fun api(query: String): JsonObject =
        Json.parseToJsonElement(http.get("$API_URL?action=query&format=json&formatversion=2&$query")).jsonObject

    companion object {
        /** Identifier of the source, kept in each recipe's origin. */
        const val SOURCE_ID = "wikibooks"

        private const val API_URL = "https://en.wikibooks.org/w/api.php"

// The English Wikibooks Cookbook writes its recipes in English.
        private const val ENGLISH = "en"
        private const val PAGE_URL = "https://en.wikibooks.org/wiki/"
        private const val FILE_URL = "https://en.wikibooks.org/wiki/Special:FilePath/"
        private const val AFRICAN_RECIPES = "Category:African recipes"

        // The area of the pages of « African recipes » that no country category holds.
        private const val AFRICAN = "African"
        private const val METRIC_RECIPES = "Category:Recipes with metric units"
        private const val LICENCE = "CC BY-SA 4.0"
        private const val ATTRIBUTION = "Wikibooks Cookbook contributors"
        private const val COOKBOOK_NAMESPACE = 102
        private const val CATEGORY_NAMESPACE = 14
        private const val PAGES_PER_REQUEST = 20
        private const val SEARCH_LIMIT = 10
        private const val RANDOM_TRIES = 5

        /** Returns the name of a recipe from its page [title], such as « Ndole » for « Cookbook:Ndole ». */
        internal fun recipeName(title: String): String = title.removePrefix("Cookbook:").trim()

        /** Returns [text] encoded for an address. */
        private fun encode(text: String) = URLEncoder.encode(text, Charsets.UTF_8)

        /** Returns the list [name] of the API's « query », or an empty one when it has none. */
        private fun JsonObject.query(name: String): JsonArray =
            (this["query"] as? JsonObject)?.get(name)?.jsonArray ?: JsonArray(emptyList())

        /** Returns the text of [field], or `null` when it is missing. */
        private fun JsonObject.text(field: String): String? = (this[field] as? JsonPrimitive)?.contentOrNull
    }
}
