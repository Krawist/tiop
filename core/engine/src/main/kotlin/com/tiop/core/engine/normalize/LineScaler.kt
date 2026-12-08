package com.tiop.core.engine.normalize

/** Shows the lines of a recipe for another number of portions, in the units a cook reads. */
interface LineScaler {
    /**
     * Reads the recipe line [text], such as « 2 pounds cocoyam leaves », and creates its [ScaledLine] with its
     * quantity multiplied by [factor]: a fraction a cook reads below 10, such as « ½ », whole numbers above, grams
     * rounded to 5.
     */
    fun scale(text: String, factor: Double): ScaledLine
}
