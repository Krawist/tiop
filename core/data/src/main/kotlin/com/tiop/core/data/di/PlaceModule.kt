package com.tiop.core.data.di

import com.tiop.core.data.place.LocationReader
import com.tiop.core.data.place.LocationReaderImpl
import com.tiop.core.data.place.PlaceReader
import com.tiop.core.data.place.PlaceReaderImpl
import com.tiop.core.data.place.PlaceRepository
import com.tiop.core.data.place.PlaceRepositoryImpl
import com.tiop.core.engine.place.PlaceRules
import com.tiop.core.engine.place.PlaceRulesImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// What the places to eat need.
@Module
@InstallIn(SingletonComponent::class)
internal interface PlaceModule {
    @Binds
    fun bindPlaceRepository(impl: PlaceRepositoryImpl): PlaceRepository

    @Binds
    fun bindPlaceReader(impl: PlaceReaderImpl): PlaceReader

    @Binds
    fun bindLocationReader(impl: LocationReaderImpl): LocationReader

    @Binds
    fun bindPlaceRules(impl: PlaceRulesImpl): PlaceRules
}
