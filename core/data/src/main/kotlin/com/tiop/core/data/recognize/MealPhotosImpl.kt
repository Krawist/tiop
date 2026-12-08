package com.tiop.core.data.recognize

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.core.graphics.scale
import com.tiop.core.data.meal.MealRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

// A difference hash compares each pixel with its right neighbour on a picture of 9 by 8 pixels: 64 bits.
private const val HASH_WIDTH = 9
private const val HASH_HEIGHT = 8
private const val FOLDER = "meal_photos"

/** Default implementation for [MealPhotos], in the files of the app, with difference hashes. */
@Singleton
internal class MealPhotosImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val meals: MealRepository,
) : MealPhotos {
    override suspend fun save(photo: ByteArray): String = withContext(Dispatchers.IO) {
        val folder = File(context.filesDir, FOLDER).apply { mkdirs() }
        File(folder, "${UUID.randomUUID()}.jpg").also { it.writeBytes(photo) }.path
    }

    override suspend fun examples(): List<Pair<String, Long>> = withContext(Dispatchers.IO) {
        meals.mealsBetween(from = Instant.EPOCH, to = Instant.now()).first()
            .mapNotNull { meal ->
                meal.photoUri?.let(::File)?.takeIf { it.exists() }?.let { hashOf(it.readBytes()) }
                    ?.let { meal.dishId to it }
            }
    }

    override fun hashOf(photo: ByteArray): Long? = BitmapFactory.decodeByteArray(photo, 0, photo.size)?.let { bitmap ->
        val small = bitmap.scale(HASH_WIDTH, HASH_HEIGHT)
        (0 until HASH_HEIGHT)
            .flatMap { y ->
                (0 until HASH_WIDTH - 1).map { x ->
                    lightOf(small.getPixel(x, y)) >
                        lightOf(small.getPixel(x + 1, y))
                }
            }
            .fold(0L) { hash, lighter -> (hash shl 1) or if (lighter) 1L else 0L }
    }
}

/** Returns how light the [color] is, from its red, green and blue. */
private fun lightOf(color: Int): Int = Color.red(color) + Color.green(color) + Color.blue(color)
