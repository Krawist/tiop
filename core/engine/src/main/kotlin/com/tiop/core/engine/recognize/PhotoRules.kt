package com.tiop.core.engine.recognize

/** Compares the photo of a plate with the user's own photos, before any model. */
interface PhotoRules {
    /**
     * Reads the [hash] of a photo and the hashes of the user's confirmed photos, [examples], each with its dish, and
     * returns the dish of the photos that look the same; `null` when none does, or when two dishes do.
     */
    fun closest(hash: Long, examples: Collection<Pair<String, Long>>): String?
}
