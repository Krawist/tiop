package com.tiop.core.data.di

import com.tiop.core.data.catalogue.CatalogueImporter
import com.tiop.core.data.catalogue.CatalogueImporterImpl
import com.tiop.core.data.catalogue.CatalogueReader
import com.tiop.core.data.catalogue.CatalogueReaderImpl
import com.tiop.core.data.food.FoodTableImporter
import com.tiop.core.data.food.FoodTableImporterImpl
import com.tiop.core.data.food.FoodTableReader
import com.tiop.core.data.food.FoodTableReaderImpl
import com.tiop.core.sources.catalogue.CatalogueCodec
import com.tiop.core.sources.catalogue.CatalogueCodecImpl
import com.tiop.core.sources.food.FoodTableParser
import com.tiop.core.sources.food.FoodTableParserImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Binds what imports the content the app ships: the food composition table and the base catalogue. */
@Module
@InstallIn(SingletonComponent::class)
internal interface ImportModule {
    @Binds
    fun bindFoodTableImporter(impl: FoodTableImporterImpl): FoodTableImporter

    @Binds
    fun bindFoodTableReader(impl: FoodTableReaderImpl): FoodTableReader

    @Binds
    fun bindFoodTableParser(impl: FoodTableParserImpl): FoodTableParser

    @Binds
    fun bindCatalogueImporter(impl: CatalogueImporterImpl): CatalogueImporter

    @Binds
    fun bindCatalogueReader(impl: CatalogueReaderImpl): CatalogueReader

    @Binds
    fun bindCatalogueCodec(impl: CatalogueCodecImpl): CatalogueCodec
}
