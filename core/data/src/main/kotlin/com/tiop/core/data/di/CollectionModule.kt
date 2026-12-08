package com.tiop.core.data.di

import com.tiop.core.data.collection.CollectionRepository
import com.tiop.core.data.collection.CollectionRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// The collections of recipes.
@Module
@InstallIn(SingletonComponent::class)
internal interface CollectionModule {
    @Binds
    fun bindCollectionRepository(impl: CollectionRepositoryImpl): CollectionRepository
}
