package com.tiop.core.data.discover

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.tiop.core.data.youtube.SourceSettings
import com.tiop.core.data.youtube.YouTubeDiscovery
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.Clock
import kotlinx.coroutines.flow.first

// « Nouveautés » brings a handful of recipes a week.
private const val WEEKLY_RECIPES = 6

/**
 * Fetches a few new recipes from the sources each week, and the new videos of the YouTube channels, for « Nouveautés »
 * in « Pour toi »; then remembers when the sources were checked.
 */
@HiltWorker
internal class DiscoveryWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val discovery: RecipeDiscovery,
    private val youTube: YouTubeDiscovery,
    private val settings: SourceSettings,
    private val clock: Clock,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        discovery.refresh(WEEKLY_RECIPES)
        if (settings.isOn(SourceSettings.YOUTUBE).first()) youTube.refresh()
        settings.setLastCheck(clock.instant())
        return Result.success()
    }
}
