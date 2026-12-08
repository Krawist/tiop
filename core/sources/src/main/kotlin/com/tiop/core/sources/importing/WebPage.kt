package com.tiop.core.sources.importing

/**
 * A web page read for its recipe.
 *
 * @property url Its address.
 * @property title Its title; empty when it has none.
 * @property text Its visible text, without its code, at most a few tens of thousands of letters.
 * @property recipeJson The schema.org `Recipe` objects of its JSON-LD, as JSON texts; empty when it has none.
 */
data class WebPage(val url: String, val title: String, val text: String, val recipeJson: List<String>)
