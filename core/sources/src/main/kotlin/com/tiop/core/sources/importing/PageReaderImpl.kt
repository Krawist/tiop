package com.tiop.core.sources.importing

import com.tiop.core.engine.source.RawIngredient
import com.tiop.core.engine.source.RawRecipe
import java.net.URI
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

// What a model reads of a page: enough for any recipe, without the menus and comments of a long page.
private const val MAX_TEXT = 30_000

private val LdScript = Regex(
    """<script[^>]*type=["']application/ld\+json["'][^>]*>(.*?)</script>""",
    setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE),
)
private val Title = Regex("""<title[^>]*>(.*?)</title>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
private val Hidden = Regex(
    """<(script|style|noscript|svg|nav|footer|header)[^>]*>.*?</\1>""",
    setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE),
)
private val Number = Regex("""\d+""")

/** Default implementation for [PageReader]. */
class PageReaderImpl : PageReader {
    override fun pageOf(url: String, html: String): WebPage = WebPage(
        url = url,
        title = Title.find(html)?.groupValues?.get(1)?.let(::plainText).orEmpty(),
        text = plainText(html.replace(Hidden, " ")).take(MAX_TEXT),
        recipeJson = LdScript.findAll(html).flatMap { recipesIn(it.groupValues[1]) }.map { it.toString() }.toList(),
    )

    override fun recipeOf(page: WebPage): RawRecipe? = page.recipeJson.firstOrNull()?.let { json ->
        val recipe = Json.parseToJsonElement(json) as JsonObject
        val lines = recipe.texts("recipeIngredient")
        lines.takeIf { it.isNotEmpty() }?.let {
            val host = URI(page.url).host.orEmpty().removePrefix("www.")
            RawRecipe(
                source = host,
                externalId = URI(page.url).path.orEmpty().trim('/').ifEmpty { host },
                url = page.url,
                name = recipe.text("name") ?: page.title,
                servings = recipe["recipeYield"]?.let(::firstText)?.let { Number.find(it)?.value?.toIntOrNull() },
                totalMinutes = (recipe.text("totalTime") ?: recipe.text("cookTime"))?.let(::minutesOf),
                ingredients = lines.map { line -> RawIngredient(text = line, name = null, measure = null) },
                steps = stepsOf(recipe["recipeInstructions"]),
                area = recipe.text("recipeCuisine"),
                category = recipe.text("recipeCategory"),
                tags = emptySet(),
                photoUrl = recipe["image"]?.let(::imageOf),
                videoUrl = null,
                licence = null,
                attribution = recipe["author"]?.let(::authorOf) ?: host,
                revision = null,
            )
        }
    }
}
