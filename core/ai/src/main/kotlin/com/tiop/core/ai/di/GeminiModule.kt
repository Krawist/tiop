package com.tiop.core.ai.di

import com.tiop.core.ai.gemini.GeminiApi
import com.tiop.core.ai.gemini.GeminiApiImpl
import com.tiop.core.ai.gemini.GeminiClient
import com.tiop.core.ai.gemini.GeminiClientImpl
import com.tiop.core.ai.gemini.VideoRecipeExtractorImpl
import com.tiop.core.data.discover.VideoRecipeExtractor
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// Gemini, which reads the YouTube videos.
@Module
@InstallIn(SingletonComponent::class)
internal interface GeminiModule {
    @Binds
    fun bindGeminiApi(impl: GeminiApiImpl): GeminiApi

    @Binds
    fun bindGeminiClient(impl: GeminiClientImpl): GeminiClient

    @Binds
    fun bindVideoRecipeExtractor(impl: VideoRecipeExtractorImpl): VideoRecipeExtractor
}
