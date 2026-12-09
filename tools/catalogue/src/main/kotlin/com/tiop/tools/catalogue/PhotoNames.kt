package com.tiop.tools.catalogue

import com.tiop.core.engine.text.searchKey

private val Parentheses = Regex("""\([^)]*\)""")
private val Spaces = Regex("""\s+""")

// A name left with one word once its area is taken out, such as « Salad » for « Chadian Salad », names any dish.
private const val MIN_WORDS_WITHOUT_AREA = 2

/**
 * Returns the names to search a photo of the dish [name] by, the most precise first: the name without what is in
 * parentheses (« Tamina » for « Tamina (Algerian Semolina Honey Dessert) »), which describes the dish rather than
 * names it, then the [others] names given for it, then each of them without the words of the [areas], such as
 * « Jollof Rice » for « Liberian Jollof Rice », when two words or more are left.
 */
internal fun photoNamesOf(name: String, others: Collection<String>, areas: Collection<String>): List<String> {
    val areaWords = areas.flatMap { searchKey(it).split(Spaces) }.toSet()
    val cleaned = (listOf(name.replace(Parentheses, " ")) + others).map { it.replace(Spaces, " ").trim() }
    val withoutArea = cleaned
        .map { text -> text.split(" ").filterNot { searchKey(it) in areaWords } }
        .filter { it.size >= MIN_WORDS_WITHOUT_AREA }
        .map { it.joinToString(" ") }
    return (cleaned + withoutArea).filter { it.isNotEmpty() }.distinct()
}
