package com.tiop

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.tiop.core.data.food.FoodTableImport
import dagger.hilt.android.HiltAndroidApp
import io.github.krawist.design.glass.supportsGlassBlur
import javax.inject.Inject

@HiltAndroidApp
internal class TiopApplication :
    Application(),
    Configuration.Provider {
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    /** Whether glass surfaces blur, chosen once per process, never per frame or per screen. */
    val glassBlur: Boolean by lazy { supportsGlassBlur() }

    // Workers get their dependencies from Hilt; WorkManager starts on demand with this configuration.
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        FoodTableImport.schedule(this)
    }
}
