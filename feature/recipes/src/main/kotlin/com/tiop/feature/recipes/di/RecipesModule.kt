package com.tiop.feature.recipes.di

import com.tiop.feature.recipes.detail.PortionNutritionRules
import com.tiop.feature.recipes.detail.PortionNutritionRulesImpl
import com.tiop.feature.recipes.detail.RecipeRules
import com.tiop.feature.recipes.detail.RecipeRulesImpl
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
    fun bindPortionNutritionRules(impl: PortionNutritionRulesImpl): PortionNutritionRules
}
