package com.tiop.core.data.youtube

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Default implementation for [SourceSettings], in the preferences. */
@Singleton
internal class SourceSettingsImpl @Inject constructor(private val dataStore: DataStore<Preferences>) : SourceSettings {
    override fun isOn(source: String): Flow<Boolean> = dataStore.data.map { it[keyOf(source)] ?: true }

    override suspend fun setOn(source: String, on: Boolean) {
        dataStore.edit { it[keyOf(source)] = on }
    }

    override val lastCheck: Flow<Instant?> = dataStore.data.map { it[LastCheck]?.let(Instant::ofEpochMilli) }

    override suspend fun setLastCheck(at: Instant) {
        dataStore.edit { it[LastCheck] = at.toEpochMilli() }
    }

    /** Returns the key that keeps whether the source [source] is read. */
    private fun keyOf(source: String) = booleanPreferencesKey("source_on_$source")

    private companion object {
        val LastCheck = longPreferencesKey("sources_last_check")
    }
}
