package com.tiop.core.data.di

import com.tiop.core.data.meal.MorningAnswerRepository
import com.tiop.core.data.meal.MorningAnswerRepositoryImpl
import com.tiop.core.data.preferences.CoachTipRepository
import com.tiop.core.data.preferences.CoachTipRepositoryImpl
import com.tiop.core.data.preferences.ReminderSettingsRepository
import com.tiop.core.data.preferences.ReminderSettingsRepositoryImpl
import com.tiop.core.engine.meal.ReminderRules
import com.tiop.core.engine.meal.ReminderRulesImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// What the morning question and the suggestion before the meal need.
@Module
@InstallIn(SingletonComponent::class)
internal interface ReminderModule {
    @Binds
    fun bindMorningAnswerRepository(impl: MorningAnswerRepositoryImpl): MorningAnswerRepository

    @Binds
    fun bindReminderSettingsRepository(impl: ReminderSettingsRepositoryImpl): ReminderSettingsRepository

    @Binds
    fun bindReminderRules(impl: ReminderRulesImpl): ReminderRules

    @Binds
    fun bindCoachTipRepository(impl: CoachTipRepositoryImpl): CoachTipRepository
}
