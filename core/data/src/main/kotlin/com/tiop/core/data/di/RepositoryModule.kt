package com.tiop.core.data.di

import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.catalogue.DishRepositoryImpl
import com.tiop.core.data.catalogue.ExclusionRepository
import com.tiop.core.data.catalogue.ExclusionRepositoryImpl
import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.data.catalogue.IngredientRepositoryImpl
import com.tiop.core.data.meal.LeftoverRepository
import com.tiop.core.data.meal.LeftoverRepositoryImpl
import com.tiop.core.data.meal.MealLogger
import com.tiop.core.data.meal.MealLoggerImpl
import com.tiop.core.data.meal.MealRepository
import com.tiop.core.data.meal.MealRepositoryImpl
import com.tiop.core.data.meal.WeekReview
import com.tiop.core.data.meal.WeekReviewImpl
import com.tiop.core.data.nutrition.NutritionProfileRepository
import com.tiop.core.data.nutrition.NutritionProfileRepositoryImpl
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.data.preferences.UserPreferencesRepositoryImpl
import com.tiop.core.data.security.SecretCipher
import com.tiop.core.data.security.SecretCipherImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface RepositoryModule {
    @Binds
    fun bindMealRepository(impl: MealRepositoryImpl): MealRepository

    @Binds
    fun bindWeekReview(impl: WeekReviewImpl): WeekReview

    @Binds
    fun bindMealLogger(impl: MealLoggerImpl): MealLogger

    @Binds
    fun bindLeftoverRepository(impl: LeftoverRepositoryImpl): LeftoverRepository

    @Binds
    fun bindDishRepository(impl: DishRepositoryImpl): DishRepository

    @Binds
    fun bindExclusionRepository(impl: ExclusionRepositoryImpl): ExclusionRepository

    @Binds
    fun bindIngredientRepository(impl: IngredientRepositoryImpl): IngredientRepository

    @Binds
    fun bindNutritionProfileRepository(impl: NutritionProfileRepositoryImpl): NutritionProfileRepository

    @Binds
    fun bindUserPreferencesRepository(impl: UserPreferencesRepositoryImpl): UserPreferencesRepository

    @Binds
    fun bindSecretCipher(impl: SecretCipherImpl): SecretCipher
}
