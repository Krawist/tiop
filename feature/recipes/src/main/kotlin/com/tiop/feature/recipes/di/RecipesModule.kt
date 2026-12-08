package com.tiop.feature.recipes.di

import com.tiop.feature.recipes.cooking.CookingTimerAlarm
import com.tiop.feature.recipes.cooking.CookingTimerAlarmImpl
import com.tiop.feature.recipes.detail.RecipeRules
import com.tiop.feature.recipes.detail.RecipeRulesImpl
import com.tiop.feature.recipes.importing.ImportRunner
import com.tiop.feature.recipes.importing.ImportRunnerImpl
import com.tiop.feature.recipes.sharing.SharedFileReader
import com.tiop.feature.recipes.sharing.SharedFileReaderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface RecipesModule {
    @Binds
    fun bindRecipeRules(impl: RecipeRulesImpl): RecipeRules

    @Binds
    fun bindCookingTimerAlarm(impl: CookingTimerAlarmImpl): CookingTimerAlarm

    @Binds
    fun bindImportRunner(impl: ImportRunnerImpl): ImportRunner

    @Binds
    fun bindSharedFileReader(impl: SharedFileReaderImpl): SharedFileReader
}
