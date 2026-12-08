package com.tiop.core.data.recognize

/** Keeps the photos of the meals, which the recognition of a plate learns from. */
interface MealPhotos {
    /** Saves the [photo] (a JPEG) of a meal and returns where it is kept, for the meal's `photoUri`. */
    suspend fun save(photo: ByteArray): String

    /** Returns the hash of each photo of a meal logged, with the dish of that meal. */
    suspend fun examples(): List<Pair<String, Long>>

    /** Returns the hash of the [photo], or `null` when it cannot be read as a picture. */
    fun hashOf(photo: ByteArray): Long?
}
