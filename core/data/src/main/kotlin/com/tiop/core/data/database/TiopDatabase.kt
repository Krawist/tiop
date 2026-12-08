package com.tiop.core.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.tiop.core.data.database.dao.NutritionProfileDao
import com.tiop.core.data.database.entity.NutrientZoneOverrideEntity
import com.tiop.core.data.database.entity.NutritionProfileEntity

/** Local database of Tiop. */
@Database(
    entities = [
        NutritionProfileEntity::class,
        NutrientZoneOverrideEntity::class,
    ],
    version = 1,
)
@TypeConverters(DatabaseConverters::class)
internal abstract class TiopDatabase : RoomDatabase() {
    abstract fun nutritionProfileDao(): NutritionProfileDao
}
