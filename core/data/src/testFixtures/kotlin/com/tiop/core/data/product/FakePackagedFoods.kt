package com.tiop.core.data.product

import com.tiop.core.engine.product.PackagedProduct

/** A [PackagedFoods] that gives what the test sets and remembers what was described, for other modules' tests. */
class FakePackagedFoods : PackagedFoods {
    /** The dishes [dishOf] gives, by barcode; a barcode missing is unknown. */
    var dishes: Map<String, String> = emptyMap()

    /** The products given to [saveDescribed], in order. */
    val described = mutableListOf<PackagedProduct>()

    override suspend fun dishOf(barcode: String): String? = dishes[barcode]

    override suspend fun saveDescribed(product: PackagedProduct): String {
        described += product
        return "dish-off-${product.barcode}"
    }
}
