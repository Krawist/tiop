package com.tiop.core.engine.recognize

import javax.inject.Inject
import javax.inject.Singleton

// Two photos of the same plate differ by a few bits of their 64-bit hash; another plate by twenty or more.
private const val SAME_PLATE_BITS = 8

/** Default implementation for [PhotoRules], on difference hashes of 64 bits. */
@Singleton
class PhotoRulesImpl @Inject constructor() : PhotoRules {
    override fun closest(hash: Long, examples: Collection<Pair<String, Long>>): String? = examples
        .filter { (_, example) -> java.lang.Long.bitCount(hash xor example) <= SAME_PLATE_BITS }
        .map { it.first }
        .distinct()
        // Two dishes as close: the photo does not tell them apart, the model will.
        .singleOrNull()
}
