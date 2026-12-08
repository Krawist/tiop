package com.tiop.core.data.di

import com.tiop.core.data.nutrition.NutritionProfileRepository
import com.tiop.core.data.nutrition.NutritionProfileRepositoryImpl
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.data.preferences.UserPreferencesRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface RepositoryModule {
    @Binds
    fun bindNutritionProfileRepository(impl: NutritionProfileRepositoryImpl): NutritionProfileRepository

    @Binds
    fun bindUserPreferencesRepository(impl: UserPreferencesRepositoryImpl): UserPreferencesRepository
}
