package com.tiop.core.data.di

import com.tiop.core.data.importing.RecipeImporter
import com.tiop.core.data.importing.RecipeImporterImpl
import com.tiop.core.sources.importing.PageReader
import com.tiop.core.sources.importing.PageReaderImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// Importing a recipe the user shares to Tiop.
@Module
@InstallIn(SingletonComponent::class)
internal interface RecipeImportModule {
    @Binds
    fun bindRecipeImporter(impl: RecipeImporterImpl): RecipeImporter

    companion object {
        @Provides
        fun providePageReader(): PageReader = PageReaderImpl()
    }
}
