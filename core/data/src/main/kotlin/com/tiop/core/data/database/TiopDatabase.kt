package com.tiop.core.data.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.tiop.core.data.database.dao.DishDao
import com.tiop.core.data.database.dao.ExclusionDao
import com.tiop.core.data.database.dao.IngredientDao
import com.tiop.core.data.database.dao.NutritionProfileDao
import com.tiop.core.data.database.entity.DishEntity
import com.tiop.core.data.database.entity.DishIngredientEntity
import com.tiop.core.data.database.entity.DishStepEntity
import com.tiop.core.data.database.entity.ExclusionEntity
import com.tiop.core.data.database.entity.IngredientAliasEntity
import com.tiop.core.data.database.entity.IngredientEntity
import com.tiop.core.data.database.entity.NutrientZoneOverrideEntity
import com.tiop.core.data.database.entity.NutritionProfileEntity
import com.tiop.core.data.database.entity.RecipeOriginEntity

/** Local database of Tiop. Every new version comes with its migration; the schemas are in `schemas/`. */
@Database(
    entities = [
        NutritionProfileEntity::class,
        NutrientZoneOverrideEntity::class,
        IngredientEntity::class,
        IngredientAliasEntity::class,
        DishEntity::class,
        DishIngredientEntity::class,
        DishStepEntity::class,
        RecipeOriginEntity::class,
        ExclusionEntity::class,
    ],
    version = 4,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
    ],
)
@TypeConverters(DatabaseConverters::class)
internal abstract class TiopDatabase : RoomDatabase() {
    abstract fun nutritionProfileDao(): NutritionProfileDao

    abstract fun ingredientDao(): IngredientDao

    abstract fun dishDao(): DishDao

    abstract fun exclusionDao(): ExclusionDao
}
