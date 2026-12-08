package com.tiop.core.ai.di

import com.tiop.core.ai.AiKeyRepository
import com.tiop.core.ai.AiKeyRepositoryImpl
import com.tiop.core.ai.AiRouter
import com.tiop.core.ai.AiRouterImpl
import com.tiop.core.ai.ClaudeClient
import com.tiop.core.ai.ClaudeClientImpl
import com.tiop.core.ai.ClaudeRecipeReader
import com.tiop.core.ai.IngredientMatcher
import com.tiop.core.ai.IngredientMatcherImpl
import com.tiop.core.ai.LinePickerImpl
import com.tiop.core.ai.claude.ClaudeApiFactory
import com.tiop.core.ai.claude.ClaudeApiFactoryImpl
import com.tiop.core.ai.gemini.GeminiApi
import com.tiop.core.ai.gemini.GeminiApiImpl
import com.tiop.core.ai.gemini.GeminiClient
import com.tiop.core.ai.gemini.GeminiClientImpl
import com.tiop.core.ai.gemini.VideoRecipeExtractorImpl
import com.tiop.core.data.discover.LinePicker
import com.tiop.core.data.discover.VideoRecipeExtractor
import com.tiop.core.data.importing.RecipeReader
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface AiModule {
    @Binds
    fun bindAiKeyRepository(impl: AiKeyRepositoryImpl): AiKeyRepository

    @Binds
    fun bindAiRouter(impl: AiRouterImpl): AiRouter

    @Binds
    fun bindClaudeClient(impl: ClaudeClientImpl): ClaudeClient

    @Binds
    fun bindIngredientMatcher(impl: IngredientMatcherImpl): IngredientMatcher

    @Binds
    fun bindLinePicker(impl: LinePickerImpl): LinePicker

    @Binds
    fun bindRecipeReader(impl: ClaudeRecipeReader): RecipeReader

    @Binds
    fun bindGeminiApi(impl: GeminiApiImpl): GeminiApi

    @Binds
    fun bindGeminiClient(impl: GeminiClientImpl): GeminiClient

    @Binds
    fun bindVideoRecipeExtractor(impl: VideoRecipeExtractorImpl): VideoRecipeExtractor

    @Binds
    fun bindClaudeApiFactory(impl: ClaudeApiFactoryImpl): ClaudeApiFactory
}
