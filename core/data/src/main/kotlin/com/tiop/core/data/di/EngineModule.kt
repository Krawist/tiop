package com.tiop.core.data.di

import com.tiop.core.engine.catalogue.ExclusionRules
import com.tiop.core.engine.catalogue.ExclusionRulesImpl
import com.tiop.core.engine.meal.PortionRules
import com.tiop.core.engine.meal.PortionRulesImpl
import com.tiop.core.engine.normalize.LineScaler
import com.tiop.core.engine.normalize.LineScalerImpl
import com.tiop.core.engine.normalize.StepIngredients
import com.tiop.core.engine.normalize.StepIngredientsImpl
import com.tiop.core.engine.nutrition.DailyNeeds
import com.tiop.core.engine.nutrition.DailyNeedsImpl
import com.tiop.core.engine.nutrition.DishNutrition
import com.tiop.core.engine.nutrition.DishNutritionImpl
import com.tiop.core.engine.nutrition.NutrientStatuses
import com.tiop.core.engine.nutrition.NutrientStatusesImpl
import com.tiop.core.engine.week.BalanceRules
import com.tiop.core.engine.week.BalanceRulesImpl
import com.tiop.core.engine.week.RhythmRules
import com.tiop.core.engine.week.RhythmRulesImpl
import com.tiop.core.engine.week.WeekJudge
import com.tiop.core.engine.week.WeekJudgeImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// The rules of `:core:engine` have no Hilt of their own: they are bound here, next to the data they read.
@Module
@InstallIn(SingletonComponent::class)
internal interface EngineModule {
    @Binds
    fun bindExclusionRules(impl: ExclusionRulesImpl): ExclusionRules

    @Binds
    fun bindDailyNeeds(impl: DailyNeedsImpl): DailyNeeds

    @Binds
    fun bindDishNutrition(impl: DishNutritionImpl): DishNutrition

    @Binds
    fun bindNutrientStatuses(impl: NutrientStatusesImpl): NutrientStatuses

    @Binds
    fun bindPortionRules(impl: PortionRulesImpl): PortionRules

    @Binds
    fun bindLineScaler(impl: LineScalerImpl): LineScaler

    @Binds
    fun bindStepIngredients(impl: StepIngredientsImpl): StepIngredients

    @Binds
    fun bindBalanceRules(impl: BalanceRulesImpl): BalanceRules

    @Binds
    fun bindWeekJudge(impl: WeekJudgeImpl): WeekJudge

    @Binds
    fun bindRhythmRules(impl: RhythmRulesImpl): RhythmRules
}
