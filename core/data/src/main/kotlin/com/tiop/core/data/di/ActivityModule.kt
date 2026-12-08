package com.tiop.core.data.di

import com.tiop.core.data.activity.ActivityReader
import com.tiop.core.data.activity.ActivityReaderImpl
import com.tiop.core.data.activity.ActivityRepository
import com.tiop.core.data.activity.ActivityRepositoryImpl
import com.tiop.core.data.activity.ActivitySync
import com.tiop.core.data.activity.ActivitySyncImpl
import com.tiop.core.data.health.HealthReader
import com.tiop.core.data.health.HealthReaderImpl
import com.tiop.core.data.nutrition.NeedsReader
import com.tiop.core.data.nutrition.NeedsReaderImpl
import com.tiop.core.engine.activity.ActivityRules
import com.tiop.core.engine.activity.ActivityRulesImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// What reading the activity and the weight from Samsung Health needs.
@Module
@InstallIn(SingletonComponent::class)
internal interface ActivityModule {
    @Binds
    fun bindActivityRepository(impl: ActivityRepositoryImpl): ActivityRepository

    @Binds
    fun bindActivityReader(impl: ActivityReaderImpl): ActivityReader

    @Binds
    fun bindActivitySync(impl: ActivitySyncImpl): ActivitySync

    @Binds
    fun bindHealthReader(impl: HealthReaderImpl): HealthReader

    @Binds
    fun bindActivityRules(impl: ActivityRulesImpl): ActivityRules

    @Binds
    fun bindNeedsReader(impl: NeedsReaderImpl): NeedsReader
}
