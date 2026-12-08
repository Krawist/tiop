package com.tiop.core.data.importing

import com.tiop.core.engine.source.RawRecipe
import com.tiop.core.sources.importing.WebPage

/** Reads a recipe with Claude, in a page without structured data or in a photo of a printed recipe. */
interface RecipeReader {
    /** Returns whether recipes can be read: a Claude key is saved. */
    suspend fun canRead(): Boolean

    /** Reads the text of the [page] and returns the recipe it gives, or `null` when it gives none or Claude cannot. */
    suspend fun fromPage(page: WebPage): RawRecipe?

    /**
     * Reads the [image] of a printed recipe, of the [mediaType] such as « image/jpeg », and returns the recipe it
     * shows, as [externalId]; `null` when it shows none or Claude cannot.
     */
    suspend fun fromPhoto(image: ByteArray, mediaType: String, externalId: String): RawRecipe?
}
