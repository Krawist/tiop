package com.tiop.core.data.importing

/** Imports a recipe the user shared to Tiop, which becomes a recipe of the user. */
interface RecipeImporter {
    /**
     * Imports the recipe at [link]: a YouTube video read by Gemini, or a web page read from its schema.org data, or
     * by Claude when it has none. Tells each [ImportStep] reached to [onStep].
     */
    suspend fun importLink(link: String, onStep: suspend (ImportStep) -> Unit): ImportOutcome

    /** Imports the printed recipe of the [image], of the [mediaType] such as « image/jpeg », read by Claude. */
    suspend fun importPhoto(image: ByteArray, mediaType: String, onStep: suspend (ImportStep) -> Unit): ImportOutcome
}
