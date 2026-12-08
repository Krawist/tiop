package com.tiop.core.data.youtube

import java.time.Instant
import kotlinx.coroutines.flow.Flow

/** Which recipe sources Tiop reads, and when it last checked them. */
interface SourceSettings {
    /**
     * Whether the source [source], such as « themealdb », is read; every source is read until the user turns it
     * off.
     */
    fun isOn(source: String): Flow<Boolean>

    /** Turns the source [source] [on] or off. */
    suspend fun setOn(source: String, on: Boolean)

    /** When the sources were last checked; `null` before the first check. */
    val lastCheck: Flow<Instant?>

    /** Remembers that the sources were checked [at] that time. */
    suspend fun setLastCheck(at: Instant)

    companion object {
        /** The switch of the YouTube channels, beside those of the other sources, named by their IDs. */
        const val YOUTUBE = "youtube"
    }
}
