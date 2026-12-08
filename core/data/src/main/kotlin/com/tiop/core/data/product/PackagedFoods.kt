package com.tiop.core.data.product

import com.tiop.core.engine.product.PackagedProduct

/** The packaged foods the user scans, each kept as a food of the table and a dish to log. */
interface PackagedFoods {
    /**
     * Returns the dish of the product of [barcode]: the one kept from an earlier scan, or one made from Open Food
     * Facts; `null` when Open Food Facts does not know the product. Throws when Open Food Facts cannot be reached.
     */
    suspend fun dishOf(barcode: String): String?

    /** Keeps the [product] the user described, as Open Food Facts does not know it, and returns its dish. */
    suspend fun saveDescribed(product: PackagedProduct): String
}
