package com.tiop.core.data.di

import com.tiop.core.data.youtube.ChannelRepository
import com.tiop.core.data.youtube.ChannelRepositoryImpl
import com.tiop.core.data.youtube.SourceSettings
import com.tiop.core.data.youtube.SourceSettingsImpl
import com.tiop.core.data.youtube.YouTubeDiscovery
import com.tiop.core.data.youtube.YouTubeDiscoveryImpl
import com.tiop.core.engine.youtube.VideoRules
import com.tiop.core.engine.youtube.VideoRulesImpl
import com.tiop.core.sources.http.HttpGetter
import com.tiop.core.sources.youtube.YouTubeFeed
import com.tiop.core.sources.youtube.YouTubeFeedImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// The YouTube channels as a recipe source, and the switches of the sources.
@Module
@InstallIn(SingletonComponent::class)
internal interface YouTubeModule {
    @Binds
    fun bindChannelRepository(impl: ChannelRepositoryImpl): ChannelRepository

    @Binds
    fun bindSourceSettings(impl: SourceSettingsImpl): SourceSettings

    @Binds
    fun bindYouTubeDiscovery(impl: YouTubeDiscoveryImpl): YouTubeDiscovery

    @Binds
    fun bindVideoRules(impl: VideoRulesImpl): VideoRules

    companion object {
        @Provides
        fun provideYouTubeFeed(http: HttpGetter): YouTubeFeed = YouTubeFeedImpl(http)
    }
}
