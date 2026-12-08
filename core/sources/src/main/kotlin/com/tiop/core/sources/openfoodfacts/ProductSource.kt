package com.tiop.core.sources.openfoodfacts

import com.tiop.core.engine.product.PackagedProduct

/** Finds a packaged product by its barcode. */
interface ProductSource {
    /**
     * Returns the product of [barcode], or `null` when the source does not know it. Throws when the source cannot be
     * reached.
     */
    suspend fun product(barcode: String): PackagedProduct?
}
