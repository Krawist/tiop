package com.tiop.core.engine.product

import com.tiop.core.engine.model.Ingredient

/** Turns a packaged product into a food Tiop counts. */
interface ProductRules {
    /**
     * Reads the [product] and creates its [Ingredient], identified by its barcode: its kind and whether its sugars
     * are added come from its categories, its piece is one serving.
     */
    fun ingredientOf(product: PackagedProduct): Ingredient
}
