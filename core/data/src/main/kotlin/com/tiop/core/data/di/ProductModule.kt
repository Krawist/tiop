package com.tiop.core.data.di

import com.tiop.core.data.product.PackagedFoods
import com.tiop.core.data.product.PackagedFoodsImpl
import com.tiop.core.engine.product.ProductRules
import com.tiop.core.engine.product.ProductRulesImpl
import com.tiop.core.sources.http.HttpGetter
import com.tiop.core.sources.http.HttpGetterImpl
import com.tiop.core.sources.openfoodfacts.OpenFoodFactsSource
import com.tiop.core.sources.openfoodfacts.ProductSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// What scanning a packaged food needs.
@Module
@InstallIn(SingletonComponent::class)
internal interface ProductModule {
    @Binds
    fun bindPackagedFoods(impl: PackagedFoodsImpl): PackagedFoods

    @Binds
    fun bindProductRules(impl: ProductRulesImpl): ProductRules

    @Binds
    fun bindProductSource(impl: OpenFoodFactsSource): ProductSource

    @Binds
    fun bindHttpGetter(impl: HttpGetterImpl): HttpGetter
}
