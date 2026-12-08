package com.tiop.core.data.di

import com.tiop.core.data.health.MealRecordWriter
import com.tiop.core.data.health.MealRecordWriterImpl
import com.tiop.core.data.health.MealSender
import com.tiop.core.data.health.MealSenderImpl
import com.tiop.core.engine.health.MealRecordRules
import com.tiop.core.engine.health.MealRecordRulesImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// What sending the meals to Samsung Health needs.
@Module
@InstallIn(SingletonComponent::class)
internal interface HealthModule {
    @Binds
    fun bindMealSender(impl: MealSenderImpl): MealSender

    @Binds
    fun bindMealRecordWriter(impl: MealRecordWriterImpl): MealRecordWriter

    @Binds
    fun bindMealRecordRules(impl: MealRecordRulesImpl): MealRecordRules
}
