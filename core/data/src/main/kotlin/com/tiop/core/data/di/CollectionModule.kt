package com.tiop.core.data.di

import com.tiop.core.data.collection.CollectionRepository
import com.tiop.core.data.collection.CollectionRepositoryImpl
import com.tiop.core.data.share.MenuReader
import com.tiop.core.data.share.MenuReaderImpl
import com.tiop.core.data.share.SharedFiles
import com.tiop.core.data.share.SharedFilesImpl
import com.tiop.core.sources.share.ShareCodec
import com.tiop.core.sources.share.ShareCodecImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// The collections of recipes, and what is sent to others: menus and Tiop files.
@Module
@InstallIn(SingletonComponent::class)
internal interface CollectionModule {
    @Binds
    fun bindCollectionRepository(impl: CollectionRepositoryImpl): CollectionRepository

    @Binds
    fun bindMenuReader(impl: MenuReaderImpl): MenuReader

    @Binds
    fun bindSharedFiles(impl: SharedFilesImpl): SharedFiles

    @Binds
    fun bindShareCodec(impl: ShareCodecImpl): ShareCodec
}
