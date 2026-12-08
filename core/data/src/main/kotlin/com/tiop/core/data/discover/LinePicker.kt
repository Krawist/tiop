package com.tiop.core.data.discover

/** Finds, with the model, the food that recipe lines no alias knows are made of. */
interface LinePicker {
    /**
     * Reads the ingredient [names] of recipe lines, such as « smoked mackerel », and returns the ID of the food the
     * model chose for each name it could match. Returns an empty map when no Claude key is saved.
     */
    suspend fun picks(names: Collection<String>): Map<String, String>
}
