package com.tiop.core.engine.normalize

/**
 * Finds the [AliasEntry] of an ingredient name, the way a cook writes it: accents, case, plurals and extra words such
 * as « large » or « fresh » do not matter.
 */
internal class AliasIndex(aliases: Collection<AliasEntry>) {
    private val byName: Map<String, AliasEntry> =
        aliases.flatMap { entry -> entry.names.map { nameKey(it) to entry } }.toMap()

    /**
     * Returns the entry whose name is the longest run of words of [name], with how sure the match is: 1 when the whole
     * name matches, less when only some of its words do. Returns `null` when no run of words is a known name.
     */
    fun find(name: String): Pair<AliasEntry, Double>? {
        val words = nameKey(name).split(' ').filter { it.isNotEmpty() }
        val windows = (words.size downTo 1).asSequence().flatMap { length ->
            // Longer runs first; for a run of a given length, the one that ends last first: the head of an English
            // name is its last word (« red onion »).
            (words.size - length downTo 0).asSequence().map { start -> words.subList(start, start + length) }
        }
        return windows.firstNotNullOfOrNull { window ->
            lookup(window)?.let { it to if (window.size == words.size) WHOLE_NAME else PART_OF_NAME }
        }
    }

    /** Returns the entry named by the [words], also tried without the plural of the last word. */
    private fun lookup(words: List<String>): AliasEntry? {
        val text = words.joinToString(" ")
        return byName[text] ?: singularsOf(text).firstNotNullOfOrNull { byName[it] }
    }

    private companion object {
        const val WHOLE_NAME = 1.0
        const val PART_OF_NAME = 0.7
    }
}
