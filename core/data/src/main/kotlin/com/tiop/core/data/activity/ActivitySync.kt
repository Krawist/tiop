package com.tiop.core.data.activity

/** Reads from Samsung Health the activity of the last 30 days and the newest weight, and keeps them. */
interface ActivitySync {
    /**
     * Reads and keeps the activity and the weight, when Tiop is linked to Samsung Health. Throws when Health Connect
     * cannot be reached: the values read before stay.
     */
    suspend fun sync()
}
