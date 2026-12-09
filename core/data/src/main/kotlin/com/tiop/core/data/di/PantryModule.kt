package com.tiop.core.data.di

import com.tiop.core.data.pantry.CookableReader
import com.tiop.core.data.pantry.CookableReaderImpl
import com.tiop.core.data.pantry.PantryFinder
import com.tiop.core.data.pantry.PantryFinderImpl
import com.tiop.core.data.pantry.PantryRepository
import com.tiop.core.data.pantry.PantryRepositoryImpl
import com.tiop.core.data.pantry.QuickDishReader
import com.tiop.core.data.pantry.QuickDishReaderImpl
import com.tiop.core.data.pantry.RecipeInsightReader
import com.tiop.core.data.pantry.RecipeInsightReaderImpl
import com.tiop.core.engine.normalize.PantryParser
import com.tiop.core.engine.normalize.PantryParserImpl
import com.tiop.core.engine.pantry.PantryRules
import com.tiop.core.engine.pantry.PantryRulesImpl
import com.tiop.core.engine.recipe.RecipeHighlightRules
import com.tiop.core.engine.recipe.RecipeHighlightRulesImpl
import com.tiop.core.sources.catalogue.AliasTable
import com.tiop.core.sources.catalogue.AliasTableImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// What « Ton frigo » needs.
@Module
@InstallIn(SingletonComponent::class)
internal interface PantryModule {
    @Binds
    fun bindPantryRepository(impl: PantryRepositoryImpl): PantryRepository

    @Binds
    fun bindCookableReader(impl: CookableReaderImpl): CookableReader

    @Binds
    fun bindQuickDishReader(impl: QuickDishReaderImpl): QuickDishReader

    @Binds
    fun bindPantryFinder(impl: PantryFinderImpl): PantryFinder

    @Binds
    fun bindPantryParser(impl: PantryParserImpl): PantryParser

    @Binds
    fun bindPantryRules(impl: PantryRulesImpl): PantryRules

    @Binds
    fun bindAliasTable(impl: AliasTableImpl): AliasTable

    @Binds
    fun bindRecipeHighlightRules(impl: RecipeHighlightRulesImpl): RecipeHighlightRules

    @Binds
    fun bindRecipeInsightReader(impl: RecipeInsightReaderImpl): RecipeInsightReader
}
