package com.tiop.core.engine.youtube

import com.tiop.core.engine.text.searchKey
import javax.inject.Inject
import javax.inject.Singleton

// Words of a recipe, without accents, in French and English, as the channels write them.
private val RecipeWords = listOf(
    "recette", "recipe", "comment faire", "how to make", "how to cook", "ingredient", "cuisine", "cooking", "facile",
    "easy", "sauce", "soupe", "soup", "gateau", "cake", "dessert", "poulet", "chicken", "poisson", "fish", "ndole",
    "eru", "koki", "riz", "rice", "plantain", "beignet", "jollof",
)

// Words of a video that is not a recipe: a vlog, a live, questions, a haul, a tasting.
private val NotRecipeWords = listOf(
    "vlog", "live", "en direct", "q a", "faq", "questions", "haul", "mukbang", "unboxing", "storytime", "giveaway",
    "concours", "trailer", "bande annonce", "shorts",
)

/** Default implementation for [VideoRules]. */
@Singleton
class VideoRulesImpl @Inject constructor() : VideoRules {
    override fun isLikelyRecipe(video: YouTubeVideo): Boolean {
        val title = wordsOf(video.title)
        val text = "$title${wordsOf(video.description)}"
        // The title decides what a video is not: a description often mentions lives and other videos.
        return NotRecipeWords.none { " $it " in title } && RecipeWords.any { " $it" in text }
    }

    /** Returns the words of [text] in lower case, without accents, separated and surrounded by single spaces. */
    private fun wordsOf(text: String): String =
        " " + searchKey(text).split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }.joinToString(" ") + " "
}
