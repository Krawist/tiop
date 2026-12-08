package com.tiop.core.design.image

import com.tiop.core.engine.source.TIOP_USER_AGENT
import okhttp3.OkHttpClient

/**
 * Returns the HTTP client of the photos and the map tiles, which names Tiop to the servers: Wikimedia refuses
 * OkHttp's own name, and OpenStreetMap asks every app to name itself.
 */
fun tiopHttpClient(): OkHttpClient = OkHttpClient.Builder()
    .addInterceptor { chain ->
        chain.proceed(chain.request().newBuilder().header("User-Agent", TIOP_USER_AGENT).build())
    }
    .build()
