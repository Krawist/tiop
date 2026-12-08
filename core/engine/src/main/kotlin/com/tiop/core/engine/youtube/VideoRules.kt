package com.tiop.core.engine.youtube

/** Which videos of a channel are worth reading as recipes. */
interface VideoRules {
    /**
     * Reads the title and the description of the [video] and returns whether it is likely a recipe: words of cooking,
     * and none of a vlog, a live or a question session. Costs nothing, so it runs before any model.
     */
    fun isLikelyRecipe(video: YouTubeVideo): Boolean
}
