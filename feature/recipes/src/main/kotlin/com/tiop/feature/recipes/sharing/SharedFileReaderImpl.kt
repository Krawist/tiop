package com.tiop.feature.recipes.sharing

import android.content.Context
import android.net.Uri
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// A Tiop file of many recipes stays well under this; a bigger file is not one.
private const val MAX_BYTES = 5_000_000

/** Default implementation for [SharedFileReader], through the content resolver. */
@Singleton
internal class SharedFileReaderImpl @Inject constructor(@param:ApplicationContext private val context: Context) :
    SharedFileReader {
    override suspend fun read(uri: String): String? = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openInputStream(Uri.parse(uri))?.use { input ->
                input.readNBytes(MAX_BYTES).decodeToString()
            }
        } catch (e: IOException) {
            Log.w(TAG, "The file cannot be read", e)
            null
        } catch (e: SecurityException) {
            Log.w(TAG, "The file is no longer shared", e)
            null
        }
    }

    private companion object {
        const val TAG = "SharedFileReader"
    }
}
