package com.tiop.core.data.adapt

/** How an adaptation ended. */
sealed interface AdaptOutcome {
    /**
     * The adapted recipe, kept aside until the user keeps it.
     *
     * @property dishId Its dish.
     * @property changes What changed, in short sentences.
     */
    data class Proposed(val dishId: String, val changes: List<String>) : AdaptOutcome

    /** No Claude key is saved. */
    data object NeedsKey : AdaptOutcome

    /** The model could not adapt the recipe. */
    data object Failed : AdaptOutcome
}
