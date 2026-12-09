package com.tiop.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.tiop.core.engine.model.CoachTip
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val ShownTips = stringSetPreferencesKey("shownCoachTips")

/** Default implementation for [CoachTipRepository]. */
@Singleton
internal class CoachTipRepositoryImpl @Inject constructor(private val dataStore: DataStore<Preferences>) :
    CoachTipRepository {
    override val shown: Flow<Set<CoachTip>> = dataStore.data.map { preferences ->
        preferences[ShownTips].orEmpty().mapNotNull { name -> CoachTip.entries.firstOrNull { it.name == name } }.toSet()
    }

    override suspend fun markShown(tip: CoachTip) {
        dataStore.edit { it[ShownTips] = it[ShownTips].orEmpty() + tip.name }
    }
}
