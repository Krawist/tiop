package com.tiop.core.data.di

import com.tiop.core.data.database.TiopDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// The daos of the tables added after the first versions, beside DatabaseModule, which holds the first ones.
@Module
@InstallIn(SingletonComponent::class)
internal object LaterDaoModule {
    @Provides
    fun provideMorningAnswerDao(database: TiopDatabase) = database.morningAnswerDao()

    @Provides
    fun providePantryDao(database: TiopDatabase) = database.pantryDao()

    @Provides
    fun providePlaceDao(database: TiopDatabase) = database.placeDao()

    @Provides
    fun provideDayActivityDao(database: TiopDatabase) = database.dayActivityDao()

    @Provides
    fun provideFoodExpenseDao(database: TiopDatabase) = database.foodExpenseDao()

    @Provides
    fun provideYouTubeDao(database: TiopDatabase) = database.youTubeDao()

    @Provides
    fun providePlanDao(database: TiopDatabase) = database.planDao()

    @Provides
    fun provideShoppingDao(database: TiopDatabase) = database.shoppingDao()

    @Provides
    fun provideCollectionDao(database: TiopDatabase) = database.collectionDao()
}
