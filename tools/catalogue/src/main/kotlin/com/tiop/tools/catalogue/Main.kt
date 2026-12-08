package com.tiop.tools.catalogue

import com.tiop.core.engine.merge.RecipeMergerImpl
import com.tiop.core.engine.normalize.RecipeNormalizerImpl
import com.tiop.core.sources.catalogue.AliasTableImpl
import com.tiop.core.sources.catalogue.CatalogueCodecImpl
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

// What the sources gave, kept out of the repository; `--cached` builds from it without crawling again.
private const val CRAWL_DIR = "tools/catalogue/build/crawl"

/**
 * Builds the base catalogue: `./gradlew :tools:catalogue:run --args="<version> [--cached]"`. Crawls TheMealDB and the
 * Wikibooks Cookbook (or, with `--cached`, reads the last crawl), adds the Cameroonian recipes written for Tiop
 * (`tiop-recipes.json`), normalizes, keeps the African dishes ([AfricanAreas]) but those of `dropped-recipes.json`,
 * merges them, then writes `catalogue-v<version>.json` into the app's assets, in place of the older versions, and the
 * review report into `docs/`.
 */
internal fun main(args: Array<String>) {
    val version = args.firstOrNull { it.all(Char::isDigit) }?.toInt() ?: 1
    val reuse = "--cached" in args
    val http = HttpGetterImpl()
    val skipped = mutableListOf<String>()
    val result = runBlocking {
        CatalogueBuilderImpl(normalizer = RecipeNormalizerImpl(), merger = RecipeMergerImpl(), log = ::println).build(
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
            ),
            skippedPages = { skipped },
        )
    }
    val directory = File(CATALOGUE_DIR).apply { mkdirs() }
    directory.listFiles { file -> file.name.startsWith("catalogue-v") }?.forEach { it.delete() }
    File(directory, "catalogue-v$version.json").writeText(CatalogueCodecImpl().write(result.catalogue))
    File(REPORT).writeText(reportMarkdown(result.report))
    println("${result.report.total} recipes, ${result.report.completeIds.size} with complete nutrition. See $REPORT.")
}
