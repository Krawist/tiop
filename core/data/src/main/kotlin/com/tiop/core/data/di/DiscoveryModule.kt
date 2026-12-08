package com.tiop.core.data.di

import com.tiop.core.data.adapt.RecipeAdaptation
import com.tiop.core.data.adapt.RecipeAdaptationImpl
import com.tiop.core.data.discover.DiscoverySources
import com.tiop.core.data.discover.DiscoverySourcesImpl
import com.tiop.core.data.discover.RecipeDiscovery
import com.tiop.core.data.discover.RecipeDiscoveryImpl
import com.tiop.core.data.youtube.SourceSettings
import com.tiop.core.engine.normalize.IngredientCandidates
import com.tiop.core.engine.normalize.IngredientCandidatesImpl
import com.tiop.core.engine.normalize.RecipeNormalizer
import com.tiop.core.engine.normalize.RecipeNormalizerImpl
import com.tiop.core.sources.http.HttpGetter
import com.tiop.core.sources.themealdb.TheMealDbSource
import com.tiop.core.sources.wikibooks.WikibooksCookbookSource
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// What discovering recipes from the phone needs.
@Module
@InstallIn(SingletonComponent::class)
internal interface DiscoveryModule {
    @Binds
    fun bindRecipeDiscovery(impl: RecipeDiscoveryImpl): RecipeDiscovery

    @Binds
    fun bindRecipeAdaptation(impl: RecipeAdaptationImpl): RecipeAdaptation

    @Binds
    fun bindIngredientCandidates(impl: IngredientCandidatesImpl): IngredientCandidates

    @Binds
    fun bindRecipeNormalizer(impl: RecipeNormalizerImpl): RecipeNormalizer

    companion object {
        @Provides
        fun provideDiscoverySources(http: HttpGetter, settings: SourceSettings): DiscoverySources =
            DiscoverySourcesImpl(
                all = listOf(TheMealDbSource(http), WikibooksCookbookSource(http)),
                settings = settings,
            )
    }
}
