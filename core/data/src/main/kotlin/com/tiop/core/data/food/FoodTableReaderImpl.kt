package com.tiop.core.data.food

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Default implementation for [FoodTableReader]: the asset `food/wafct-2019.json`. */
@Singleton
internal class FoodTableReaderImpl @Inject constructor(@param:ApplicationContext private val context: Context) :
    FoodTableReader {
    override suspend fun read(): String = withContext(Dispatchers.IO) {
        context.assets.open(ASSET).bufferedReader().use { it.readText() }
    }

    private companion object {
        const val ASSET = "food/wafct-2019.json"
    }
}
