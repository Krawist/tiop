package com.tiop.core.data.di

import android.content.Context
import androidx.room.Room
import com.tiop.core.data.database.TiopDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TiopDatabase =
        Room.databaseBuilder(context, TiopDatabase::class.java, "tiop.db").build()

    @Provides
    fun provideNutritionProfileDao(database: TiopDatabase) = database.nutritionProfileDao()

    @Provides
    fun provideIngredientDao(database: TiopDatabase) = database.ingredientDao()

    @Provides
    fun provideDishDao(database: TiopDatabase) = database.dishDao()

    @Provides
    fun provideExclusionDao(database: TiopDatabase) = database.exclusionDao()

    @Provides
    fun provideMealDao(database: TiopDatabase) = database.mealDao()

    @Provides
    fun provideLeftoverDao(database: TiopDatabase) = database.leftoverDao()

    @Provides
    fun provideMorningAnswerDao(database: TiopDatabase) = database.morningAnswerDao()

    @Provides
    fun providePantryDao(database: TiopDatabase) = database.pantryDao()

    @Provides
    fun providePlaceDao(database: TiopDatabase) = database.placeDao()
}
