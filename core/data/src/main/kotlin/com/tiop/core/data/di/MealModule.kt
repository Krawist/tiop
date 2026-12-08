package com.tiop.core.data.di

import com.tiop.core.data.meal.CandidateReader
import com.tiop.core.data.meal.CandidateReaderImpl
import com.tiop.core.data.meal.LeftoverRepository
import com.tiop.core.data.meal.LeftoverRepositoryImpl
import com.tiop.core.data.meal.MealLogger
import com.tiop.core.data.meal.MealLoggerImpl
import com.tiop.core.data.meal.MealRepository
import com.tiop.core.data.meal.MealRepositoryImpl
import com.tiop.core.data.meal.Suggester
import com.tiop.core.data.meal.SuggesterImpl
import com.tiop.core.data.meal.WeekReview
import com.tiop.core.data.meal.WeekReviewImpl
import com.tiop.core.data.nutrition.MealPortions
import com.tiop.core.data.nutrition.MealPortionsImpl
import com.tiop.core.data.nutrition.NutrientDetailsReader
import com.tiop.core.data.nutrition.NutrientDetailsReaderImpl
import com.tiop.core.data.nutrition.NutritionReader
import com.tiop.core.data.nutrition.NutritionReaderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Binds the meals, the leftovers and what is read from them: the week, the suggestion. */
@Module
@InstallIn(SingletonComponent::class)
internal interface MealModule {
    @Binds
    fun bindMealRepository(impl: MealRepositoryImpl): MealRepository

    @Binds
    fun bindLeftoverRepository(impl: LeftoverRepositoryImpl): LeftoverRepository

    @Binds
    fun bindMealLogger(impl: MealLoggerImpl): MealLogger

    @Binds
    fun bindWeekReview(impl: WeekReviewImpl): WeekReview

    @Binds
    fun bindCandidateReader(impl: CandidateReaderImpl): CandidateReader

    @Binds
    fun bindMealPortions(impl: MealPortionsImpl): MealPortions

    @Binds
    fun bindNutrientDetailsReader(impl: NutrientDetailsReaderImpl): NutrientDetailsReader

    @Binds
    fun bindNutritionReader(impl: NutritionReaderImpl): NutritionReader

    @Binds
    fun bindSuggester(impl: SuggesterImpl): Suggester
}
