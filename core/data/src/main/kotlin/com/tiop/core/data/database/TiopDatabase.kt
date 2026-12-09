package com.tiop.core.data.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.tiop.core.data.database.dao.CollectionDao
import com.tiop.core.data.database.dao.DayActivityDao
import com.tiop.core.data.database.dao.DishDao
import com.tiop.core.data.database.dao.ExclusionDao
import com.tiop.core.data.database.dao.FoodExpenseDao
import com.tiop.core.data.database.dao.IngredientDao
import com.tiop.core.data.database.dao.LeftoverDao
import com.tiop.core.data.database.dao.MealDao
import com.tiop.core.data.database.dao.MorningAnswerDao
import com.tiop.core.data.database.dao.NutritionProfileDao
import com.tiop.core.data.database.dao.PantryDao
import com.tiop.core.data.database.dao.PlaceDao
import com.tiop.core.data.database.dao.PlanDao
import com.tiop.core.data.database.dao.ShoppingDao
import com.tiop.core.data.database.dao.YouTubeDao
import com.tiop.core.data.database.entity.CollectionDishEntity
import com.tiop.core.data.database.entity.CollectionEntity
import com.tiop.core.data.database.entity.DayActivityEntity
import com.tiop.core.data.database.entity.DishEntity
import com.tiop.core.data.database.entity.DishIngredientEntity
import com.tiop.core.data.database.entity.DishStepEntity
import com.tiop.core.data.database.entity.DishTextEntity
import com.tiop.core.data.database.entity.ExclusionEntity
import com.tiop.core.data.database.entity.FoodExpenseEntity
import com.tiop.core.data.database.entity.IngredientAliasEntity
import com.tiop.core.data.database.entity.IngredientEntity
import com.tiop.core.data.database.entity.LeftoverEntity
import com.tiop.core.data.database.entity.MealLogEntity
import com.tiop.core.data.database.entity.MorningAnswerEntity
import com.tiop.core.data.database.entity.NutrientZoneOverrideEntity
import com.tiop.core.data.database.entity.NutritionProfileEntity
import com.tiop.core.data.database.entity.PantryItemEntity
import com.tiop.core.data.database.entity.PlaceEntity
import com.tiop.core.data.database.entity.PlanChoiceEntity
import com.tiop.core.data.database.entity.RecipeOriginEntity
import com.tiop.core.data.database.entity.ShoppingMarkEntity
import com.tiop.core.data.database.entity.YouTubeChannelEntity
import com.tiop.core.data.database.entity.YouTubeVideoEntity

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
        DishTextEntity::class,
        RecipeOriginEntity::class,
        ExclusionEntity::class,
        MealLogEntity::class,
        LeftoverEntity::class,
        MorningAnswerEntity::class,
        PantryItemEntity::class,
        PlaceEntity::class,
        DayActivityEntity::class,
        FoodExpenseEntity::class,
        YouTubeChannelEntity::class,
        YouTubeVideoEntity::class,
        PlanChoiceEntity::class,
        ShoppingMarkEntity::class,
        CollectionEntity::class,
        CollectionDishEntity::class,
    ],
    version = 16,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
        AutoMigration(from = 6, to = 7),
        AutoMigration(from = 7, to = 8),
        AutoMigration(from = 8, to = 9),
        AutoMigration(from = 9, to = 10),
        AutoMigration(from = 10, to = 11),
        AutoMigration(from = 11, to = 12),
        AutoMigration(from = 12, to = 13),
        AutoMigration(from = 13, to = 14),
        AutoMigration(from = 14, to = 15),
        AutoMigration(from = 15, to = 16),
    ],
)
@TypeConverters(DatabaseConverters::class)
// One dao per group of tables: the count grows with the tables.
@Suppress("TooManyFunctions")
internal abstract class TiopDatabase : RoomDatabase() {
    abstract fun nutritionProfileDao(): NutritionProfileDao

    abstract fun ingredientDao(): IngredientDao

    abstract fun dishDao(): DishDao

    abstract fun exclusionDao(): ExclusionDao

    abstract fun mealDao(): MealDao

    abstract fun leftoverDao(): LeftoverDao

    abstract fun morningAnswerDao(): MorningAnswerDao

    abstract fun pantryDao(): PantryDao

    abstract fun placeDao(): PlaceDao

    abstract fun dayActivityDao(): DayActivityDao

    abstract fun foodExpenseDao(): FoodExpenseDao

    abstract fun youTubeDao(): YouTubeDao

    abstract fun planDao(): PlanDao

    abstract fun shoppingDao(): ShoppingDao

    abstract fun collectionDao(): CollectionDao
}
