package com.tiop

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import com.tiop.core.data.activity.ActivitySyncSchedule
import com.tiop.core.data.cauri.CauriSyncSchedule
import com.tiop.core.data.discover.DiscoverySchedule
import com.tiop.core.data.food.FoodTableImport
import com.tiop.core.design.image.tiopImageLoader
import com.tiop.feature.today.reminder.ReminderScheduler
import dagger.hilt.android.HiltAndroidApp
import io.github.krawist.design.glass.supportsGlassBlur
import javax.inject.Inject

@HiltAndroidApp
internal class TiopApplication :
    Application(),
    Configuration.Provider,
    SingletonImageLoader.Factory {
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var reminders: ReminderScheduler

    /** Whether glass surfaces blur, chosen once per process, never per frame or per screen. */
    val glassBlur: Boolean by lazy { supportsGlassBlur() }

    // Workers get their dependencies from Hilt; WorkManager starts on demand with this configuration.
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    // The photos of the dishes load through Tiop's own loader, which names the app to the servers.
    override fun newImageLoader(context: PlatformContext): ImageLoader = tiopImageLoader(context)

    override fun onCreate() {
        super.onCreate()
        FoodTableImport.schedule(this)
        ActivitySyncSchedule.schedule(this)
        DiscoverySchedule.schedule(this)
        CauriSyncSchedule.schedule(this)
        reminders.start()
    }
}
