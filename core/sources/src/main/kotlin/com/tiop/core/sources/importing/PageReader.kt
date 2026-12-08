package com.tiop.core.sources.importing

import com.tiop.core.engine.source.RawRecipe

/** Reads recipes on web pages. */
interface PageReader {
    /** Reads the [html] of the page at [url] and creates its [WebPage]: its title, text and JSON-LD recipes. */
    fun pageOf(url: String, html: String): WebPage

    /**
     * Reads the first schema.org recipe of the [page], with no model, and creates its [RawRecipe] credited to the
     * site; `null` when the page has none, or one without ingredients.
     */
    fun recipeOf(page: WebPage): RawRecipe?
}
