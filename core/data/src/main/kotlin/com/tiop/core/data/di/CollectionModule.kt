package com.tiop.core.data.di

import com.tiop.core.data.collection.CollectionRepository
import com.tiop.core.data.collection.CollectionRepositoryImpl
import com.tiop.core.data.share.MenuReader
import com.tiop.core.data.share.MenuReaderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// The collections of recipes, and the menus sent to the person who cooks.
@Module
@InstallIn(SingletonComponent::class)
internal interface CollectionModule {
    @Binds
    fun bindCollectionRepository(impl: CollectionRepositoryImpl): CollectionRepository

    @Binds
    fun bindMenuReader(impl: MenuReaderImpl): MenuReader
}
