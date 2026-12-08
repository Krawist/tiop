package com.tiop.core.data.food

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Default implementation for [FoodTableReader]: the assets of the folder `food`. */
@Singleton
internal class FoodTableReaderImpl @Inject constructor(@param:ApplicationContext private val context: Context) :
    FoodTableReader {
    override suspend fun read(): List<String> = withContext(Dispatchers.IO) {
        context.assets.list(DIRECTORY).orEmpty()
            .map { name -> context.assets.open("$DIRECTORY/$name").bufferedReader().use { it.readText() } }
    }

    private companion object {
        const val DIRECTORY = "food"
    }
}
