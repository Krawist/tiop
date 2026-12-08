package com.tiop.core.data.database

import android.content.ContextWrapper
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

/** A database in memory with the bundled SQLite driver, for the tests of the repositories. */
internal fun inMemoryDatabase(): TiopDatabase =
    // An in-memory database with a driver never reads the context: unit tests run without Android.
    Room.inMemoryDatabaseBuilder(ContextWrapper(null), TiopDatabase::class.java)
        .setDriver(BundledSQLiteDriver())
        .build()
