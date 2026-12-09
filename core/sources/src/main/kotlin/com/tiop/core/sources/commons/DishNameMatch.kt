package com.tiop.core.sources.commons

import com.tiop.core.engine.text.searchKey

private val NotWordCharacters = Regex("""[^\p{L}\p{N}]+""")

// Small words that link the others in a name, such as « Sauce d'arachide au poulet »: a title often leaves them out.
private val LinkWords = setOf(
    "a", "and", "au", "aux", "d", "de", "des", "du", "en", "et", "in", "l", "la", "le", "les", "of", "the", "with",
)

// Words that say a photo shows food, in English and French. A name of one word, such as « Sanga », is also a place, a
// team or a person: its photo must say it is food.
private val FoodWords = setOf(
    "beans", "beef", "beverage", "bowl", "bread", "breakfast", "cake", "cassava", "cheese", "chicken", "cooked",
    "cooking", "corn", "couscous", "cuisine", "curry", "delicacy", "dessert", "dinner", "dish", "drink", "egg", "eggs",
    "fish", "flatbread", "food", "fried", "fufu", "goat", "grilled", "groundnut", "juice", "lamb", "lunch",
    "maize", "manioc", "meal", "meat", "milk", "millet", "okra", "pancake", "peanut", "plantain", "plate",
    "poisson", "pork", "porridge", "poulet", "pudding", "recipe", "repas", "rice", "riz", "roasted",
    "salad", "sauce", "sausage", "served", "snack", "soup", "soupe", "spice", "spices", "stew", "tea", "vegetable",
    "vegetables", "viande", "yam",
)

/**
 * Returns whether a photo of [title] and [description] shows the dish [name]: its title or its description holds the
 * words of the name one after the other, without case nor accents, a word maybe in the plural; the small words that
 * link the others do not count. A name of a single word, such as « Sanga » or « Gored Gored », also needs a word of
 * food in the title or the description.
 */
internal fun showsDish(title: String, description: String, name: String): Boolean {
    val food = meaningfulWordsOf(name).toSet().size > 1 || wordsOf("$title $description").any { it in FoodWords }
    return (namesDish(text = title, name = name) || namesDish(text = description, name = name)) && food
}

/**
 * Returns whether the [text] holds the words of the dish [name] one after the other, each maybe in the plural, such as
 * « Jollof rice with vegetable » for « Jollof Rice »; a name without words is never found.
 */
internal fun namesDish(text: String, name: String): Boolean {
    val words = meaningfulWordsOf(name)
    return words.isNotEmpty() &&
        meaningfulWordsOf(text).windowed(size = words.size).any { window ->
            window.zip(words).all { (found, word) -> found in setOf(word, "${word}s", "${word}es") }
        }
}

/** Returns the words of [text] in lower case and without accents, without the small words that link the others. */
private fun meaningfulWordsOf(text: String): List<String> = wordsOf(text).filterNot { it in LinkWords }

/** Returns the words of [text] in lower case and without accents. */
private fun wordsOf(text: String): List<String> = searchKey(text).split(NotWordCharacters).filter { it.isNotEmpty() }
