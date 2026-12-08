package com.tiop.core.data.catalogue

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Default implementation for [CatalogueReader]: the asset `catalogue/catalogue-v<N>.json` of the highest N. */
@Singleton
internal class CatalogueReaderImpl @Inject constructor(@param:ApplicationContext private val context: Context) :
    CatalogueReader {
    override suspend fun read(): String? = withContext(Dispatchers.IO) {
        context.assets.list(DIRECTORY).orEmpty()
            .mapNotNull { name -> Version.matchEntire(name)?.let { it.groupValues[1].toInt() to name } }
            .maxByOrNull { it.first }
            ?.let { (_, name) -> context.assets.open("$DIRECTORY/$name").bufferedReader().use { it.readText() } }
    }

    private companion object {
        const val DIRECTORY = "catalogue"
        val Version = Regex("""catalogue-v(\d+)\.json""")
    }
}
