package com.tiop.core.design.image

import android.content.Context
import coil3.ImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory

/**
 * Creates the loader of the dishes' photos for the [context] of the app: Coil, on an HTTP client that names itself
 * Tiop, since Wikimedia refuses the photos to the generic name of the library.
 */
fun tiopImageLoader(context: Context): ImageLoader = ImageLoader.Builder(context)
    .components {
        add(
            OkHttpNetworkFetcherFactory(
                callFactory = { tiopHttpClient() },
            ),
        )
    }
    .build()
