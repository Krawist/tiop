package com.tiop.core.design.image

import android.content.Context
import coil3.ImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.tiop.core.engine.source.TIOP_USER_AGENT
import okhttp3.OkHttpClient

/**
 * Creates the loader of the dishes' photos for the [context] of the app: Coil, on an HTTP client that names itself
 * Tiop, since Wikimedia refuses the photos to the generic name of the library.
 */
fun tiopImageLoader(context: Context): ImageLoader = ImageLoader.Builder(context)
    .components {
        add(
            OkHttpNetworkFetcherFactory(
                callFactory = {
                    OkHttpClient.Builder()
                        .addInterceptor { chain ->
                            chain.proceed(chain.request().newBuilder().header("User-Agent", TIOP_USER_AGENT).build())
                        }
                        .build()
                },
            ),
        )
    }
    .build()
