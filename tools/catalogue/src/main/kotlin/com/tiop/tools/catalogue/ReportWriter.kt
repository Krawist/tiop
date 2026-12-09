// The report is a page for the developer, in English, not a screen of the app: it has no string resources.
@file:Suppress("HardcodedUiText")

package com.tiop.tools.catalogue

import com.tiop.core.engine.normalize.LineMatch

// The report lists the most frequent names only: the rest are rare and cost more to review than they bring.
private const val LISTED_NAMES = 150
private const val PERCENT = 100

/** Returns the [report] as a Markdown page, for a person to review before shipping the catalogue. */
internal fun reportMarkdown(report: BuildReport): String = buildString {
    val complete = report.completeIds.size
    appendLine("# Catalogue build report")
    appendLine()
    appendLine(
        "- Recipes: ${report.total} in the catalogue (crawled: ${report.recipesBySource.entries.joinToString {
            "${it.key} ${it.value}"
        }}).",
    )
    appendLine("- Left out, of an area not kept or dropped: ${report.leftOut}.")
    appendLine("- Photos found on Wikimedia Commons: ${report.photosFound}.")
    appendLine(
        "- Left out without a photo: ${report.withoutPhoto.size}, listed in `tools/catalogue/no-photo-recipes.json`.",
    )
    appendLine(
        "- Without a translation: ${report.untranslated.size}; add them to " +
            "`tools/catalogue/translations/recipes.json`.",
    )
    appendLine("- Complete nutrition: $complete of ${report.total} (${percent(complete, report.total)} %).")
    appendLine("- Servings assumed: ${report.servingsAssumed.size}.")
    appendLine("- Skipped pages: ${report.skippedPages.size}.")
    appendLine()
    appendLine("## Cameroonian dishes (${report.cameroonian.size})")
    appendLine()
    report.cameroonian.entries.sortedBy { it.value }.forEach { (id, name) ->
        appendLine("- $name${if (id in report.completeIds) "" else " (nutrition incomplete)"}")
    }
    appendLine()
    appendLine("## Left out without a photo (${report.withoutPhoto.size})")
    appendLine()
    appendLine(
        "Add other names of a dish, such as its English name, to `tools/catalogue/photo-names.json`, and the page " +
            "of a photo that shows something else to `tools/catalogue/refused-photos.json`.",
    )
    appendLine()
    report.withoutPhoto.sortedBy { it.name }.forEach { appendLine("- ${it.name} (${it.source}, `${it.id}`)") }
    appendLine()
    appendLine("## Without a translation (${report.untranslated.size})")
    appendLine()
    report.untranslated.sortedBy { it.name }.forEach { appendLine("- ${it.name} (${it.source}, `${it.id}`)") }
    appendLine()
    appendLine("## Merges (${report.merges.size})")
    appendLine()
    appendLine("Add a pair to `tools/catalogue/refused-merges.json` to undo a merge.")
    appendLine()
    report.merges.forEach { appendLine("- `${it.primaryId}` ← ${it.mergedIds.joinToString { id -> "`$id`" }}") }
    appendLine()
    appendNames(title = "Unmatched ingredients", lines = report.unmatched)
    appendNames(title = "Low-confidence matches", lines = report.lowConfidence)
    appendLine("## Skipped pages")
    appendLine()
    report.skippedPages.forEach { appendLine("- $it") }
}

/** Appends a section listing the ingredient names of the [lines], the most frequent first, with how often they come. */
private fun StringBuilder.appendNames(title: String, lines: Collection<LineMatch>) {
    val counts = lines.groupingBy { it.name to it.ingredientId }.eachCount().entries.sortedByDescending { it.value }
    appendLine("## $title (${lines.size} lines, ${counts.size} names)")
    appendLine()
    counts.take(LISTED_NAMES).forEach { (key, count) ->
        val (name, id) = key
        appendLine("- $count × « $name »${id?.let { " → `$it`" } ?: ""}")
    }
    appendLine()
}

/** Returns [part] as a whole percentage of [total], 0 for an empty total. */
private fun percent(part: Int, total: Int): Int = if (total == 0) 0 else part * PERCENT / total
