package com.tiop.tools.catalogue

import com.tiop.core.engine.merge.RecipeMergerImpl
import com.tiop.core.engine.normalize.RecipeNormalizerImpl
import com.tiop.core.sources.catalogue.AliasTableImpl
import com.tiop.core.sources.catalogue.CatalogueCodecImpl
import com.tiop.core.sources.commons.CommonsPhotoFinder
import com.tiop.core.sources.food.FoodTableParserImpl
import com.tiop.core.sources.http.HttpGetterImpl
import com.tiop.core.sources.themealdb.TheMealDbSource
import com.tiop.core.sources.wikibooks.WikibooksCookbookSource
import java.io.File
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json

private const val FOOD_TABLES = "core/data/src/main/assets/food"
private const val CATALOGUE_DIR = "core/data/src/main/assets/catalogue"
private const val PICKS = "tools/catalogue/picks.json"
private const val REFUSED = "tools/catalogue/refused-merges.json"
private const val DROPPED = "tools/catalogue/dropped-recipes.json"
private const val REPORT = "docs/catalogue-report.md"
private const val TIOP_RECIPES = "tools/catalogue/tiop-recipes.json"
private const val PHOTO_NAMES = "tools/catalogue/photo-names.json"
private const val NO_PHOTO = "tools/catalogue/no-photo-recipes.json"
private const val REFUSED_PHOTOS = "tools/catalogue/refused-photos.json"

// The answers of Wikimedia Commons, kept so that a new build does not ask again.
private const val COMMONS_DIR = "tools/catalogue/build/commons"

// Commons asks its users to be gentle: one question every half second.
private const val COMMONS_SPACING_MILLIS = 500L

private val PrettyJson = Json { prettyPrint = true }

// What the sources gave, kept out of the repository; `--cached` builds from it without crawling again.
private const val CRAWL_DIR = "tools/catalogue/build/crawl"

/**
 * Builds the base catalogue: `./gradlew :tools:catalogue:run --args="<version> [--cached]"`. Crawls TheMealDB and the
 * Wikibooks Cookbook (or, with `--cached`, reads the last crawl), adds the Cameroonian recipes written for Tiop
 * (`tiop-recipes.json`), normalizes, keeps the African dishes ([AfricanAreas]) but those of `dropped-recipes.json`,
 * merges them, searches a photo on Wikimedia Commons for those without one (by their names and those of
 * `photo-names.json`, never with a photo of `refused-photos.json`), then writes `catalogue-v<version>.json` into the
 * app's assets, in place of the older versions, the recipes still without a photo into `no-photo-recipes.json`, and
 * the review report into `docs/`.
 */
internal fun main(args: Array<String>) {
    val version = args.firstOrNull { it.all(Char::isDigit) }?.toInt() ?: 1
    val reuse = "--cached" in args
    val http = HttpGetterImpl()
    val skipped = mutableListOf<String>()
    val result = runBlocking {
        CatalogueBuilderImpl(
            normalizer = RecipeNormalizerImpl(),
            merger = RecipeMergerImpl(),
            photos = CommonsPhotoFinder(
                CachedHttpGetter(
                    http = HttpGetterImpl(spacingMillis = COMMONS_SPACING_MILLIS),
                    directory = File(COMMONS_DIR),
                ),
                refused = File(REFUSED_PHOTOS).takeIf { it.exists() }
                    ?.let { Json.decodeFromString<Set<String>>(it.readText()) }
                    ?: emptySet(),
            ),
            log = ::println,
        ).build(
            version = version,
            sources = listOf(
                WikibooksCookbookSource(http = http, onSkip = { title, reason -> skipped += "$title: $reason" }),
                TheMealDbSource(http = http),
            ).map { CachedRecipeSource(source = it, file = File(CRAWL_DIR, "${it.id}.json"), reuse = reuse) } +
                TiopKitchenSource(File(TIOP_RECIPES)),
            inputs = BuildInputs(
                aliases = AliasTableImpl().load(),
                ingredients = File(FOOD_TABLES).listFiles().orEmpty()
                    .flatMap { FoodTableParserImpl().parse(it.readText()).ingredients },
                picks = File(PICKS).takeIf { it.exists() }
                    ?.let { Json.decodeFromString<Map<String, String>>(it.readText()) }
                    ?: emptyMap(),
                refused = File(REFUSED).takeIf { it.exists() }
                    ?.let { Json.decodeFromString<List<Set<String>>>(it.readText()) }
                    ?: emptyList(),
                dropped = File(DROPPED).takeIf { it.exists() }
                    ?.let { Json.decodeFromString<Set<String>>(it.readText()) }
                    ?: emptySet(),
                areas = AfricanAreas,
                photoNames = File(PHOTO_NAMES).takeIf { it.exists() }
                    ?.let { Json.decodeFromString<Map<String, List<String>>>(it.readText()) }
                    ?: emptyMap(),
            ),
            skippedPages = { skipped },
        )
    }
    val directory = File(CATALOGUE_DIR).apply { mkdirs() }
    directory.listFiles { file -> file.name.startsWith("catalogue-v") }?.forEach { it.delete() }
    File(directory, "catalogue-v$version.json").writeText(CatalogueCodecImpl().write(result.catalogue))
    File(NO_PHOTO).writeText(PrettyJson.encodeToString(noPhotoList(result)))
    File(REPORT).writeText(reportMarkdown(result.report))
    println("${result.report.total} recipes, ${result.report.completeIds.size} with complete nutrition. See $REPORT.")
}

/**
 * Returns the recipes without a photo of the [result], with those of the last list the catalogue does not hold yet:
 * a recipe leaves the list only once it has a photo.
 */
private fun noPhotoList(result: BuildResult): List<NoPhotoRecipe> {
    val shown = result.catalogue.recipes.map { it.dish.id }.toSet()
    val earlier = File(NO_PHOTO).takeIf { it.exists() }
        ?.let { Json.decodeFromString<List<NoPhotoRecipe>>(it.readText()) }
        .orEmpty()
    return (result.report.withoutPhoto + earlier.filterNot { it.id in shown })
        .distinctBy { it.id }
        .sortedWith(compareBy({ it.source }, { it.name }))
}
