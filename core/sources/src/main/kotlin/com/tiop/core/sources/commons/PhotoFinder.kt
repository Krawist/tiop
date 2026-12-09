package com.tiop.core.sources.commons

/** Finds a free photo of a dish. */
interface PhotoFinder {
    /**
     * Searches a photo of a dish by each of its [names] in turn, and returns the first photo free to show whose title
     * or description holds every word of the name searched; `null` when none does.
     */
    suspend fun find(names: Collection<String>): FoundPhoto?
}
