package com.tiop.core.data.youtube

import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** A [SourceSettings] in memory, for the tests of other modules. */
class FakeSourceSettings : SourceSettings {
    /** The sources turned off. */
    val off = MutableStateFlow<Set<String>>(emptySet())

    override fun isOn(source: String): Flow<Boolean> = off.map { source !in it }

    override suspend fun setOn(source: String, on: Boolean) {
        off.value = if (on) off.value - source else off.value + source
    }

    override val lastCheck = MutableStateFlow<Instant?>(null)

    override suspend fun setLastCheck(at: Instant) {
        lastCheck.value = at
    }
}
