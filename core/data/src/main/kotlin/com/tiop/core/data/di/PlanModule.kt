package com.tiop.core.data.di

import com.tiop.core.data.plan.WeekPlanReader
import com.tiop.core.data.plan.WeekPlanReaderImpl
import com.tiop.core.data.shopping.ShoppingReader
import com.tiop.core.data.shopping.ShoppingReaderImpl
import com.tiop.core.engine.plan.WeekPlanner
import com.tiop.core.engine.plan.WeekPlannerImpl
import com.tiop.core.engine.shopping.ShoppingRules
import com.tiop.core.engine.shopping.ShoppingRulesImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// The plan of the week and its shopping list.
@Module
@InstallIn(SingletonComponent::class)
internal interface PlanModule {
    @Binds
    fun bindWeekPlanReader(impl: WeekPlanReaderImpl): WeekPlanReader

    @Binds
    fun bindWeekPlanner(impl: WeekPlannerImpl): WeekPlanner

    @Binds
    fun bindShoppingReader(impl: ShoppingReaderImpl): ShoppingReader

    @Binds
    fun bindShoppingRules(impl: ShoppingRulesImpl): ShoppingRules
}
