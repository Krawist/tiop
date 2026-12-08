package com.tiop.core.engine.suggest

/** Chooses today's meal. The code decides; a model only writes the sentence. */
interface SuggestionEngine {
    /**
     * Reads the [input] and creates today's [Suggestions]: a leftover still good first, otherwise the best scored
     * dish to cook, and up to three alternatives. `null` when no dish fits. The same input always gives the same
     * suggestions.
     */
    fun suggest(input: SuggestionInput): Suggestions?
}
