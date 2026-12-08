package com.tiop.core.data.di

import com.tiop.core.data.cauri.CauriExpenses
import com.tiop.core.data.cauri.CauriExpensesImpl
import com.tiop.core.data.cauri.CauriLink
import com.tiop.core.data.cauri.CauriLinkImpl
import com.tiop.core.data.cauri.FoodExpenseRepository
import com.tiop.core.data.cauri.FoodExpenseRepositoryImpl
import com.tiop.core.engine.expense.FoodExpenseRules
import com.tiop.core.engine.expense.FoodExpenseRulesImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// The link with Cauri.
@Module
@InstallIn(SingletonComponent::class)
internal interface CauriModule {
    @Binds
    fun bindCauriLink(impl: CauriLinkImpl): CauriLink

    @Binds
    fun bindCauriExpenses(impl: CauriExpensesImpl): CauriExpenses

    @Binds
    fun bindFoodExpenseRepository(impl: FoodExpenseRepositoryImpl): FoodExpenseRepository

    @Binds
    fun bindFoodExpenseRules(impl: FoodExpenseRulesImpl): FoodExpenseRules
}
