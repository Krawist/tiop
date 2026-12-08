package com.tiop.core.data.di

import com.tiop.core.data.plan.WeekPlanReader
import com.tiop.core.data.plan.WeekPlanReaderImpl
import com.tiop.core.engine.plan.WeekPlanner
import com.tiop.core.engine.plan.WeekPlannerImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// The plan of the week.
@Module
@InstallIn(SingletonComponent::class)
internal interface PlanModule {
    @Binds
    fun bindWeekPlanReader(impl: WeekPlanReaderImpl): WeekPlanReader

    @Binds
    fun bindWeekPlanner(impl: WeekPlannerImpl): WeekPlanner
}
