package com.tiop.feature.today.reminder

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface ReminderModule {
    @Binds
    fun bindMorningPlanner(impl: MorningPlannerImpl): MorningPlanner

    @Binds
    fun bindMealPlanner(impl: MealPlannerImpl): MealPlanner

    @Binds
    fun bindReminderScheduler(impl: ReminderSchedulerImpl): ReminderScheduler
}
