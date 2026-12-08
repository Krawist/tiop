package com.tiop.core.data.recognize

/** A [MealPhotos] that keeps nothing on disk, for the tests of other modules. */
class FakeMealPhotos : MealPhotos {
    /** The photos saved, in order. */
    val saved = mutableListOf<ByteArray>()

    override suspend fun save(photo: ByteArray): String {
        saved += photo
        return "my-photo-${saved.size}"
    }

    override suspend fun examples(): List<Pair<String, Long>> = emptyList()

    override fun hashOf(photo: ByteArray): Long? = null
}
