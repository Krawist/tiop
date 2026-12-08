package com.tiop.core.data.discover

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

// « Nouveautés » brings a handful of recipes a week.
private const val WEEKLY_RECIPES = 6

/** Fetches a few new recipes from the sources each week, for « Nouveautés » in « Pour toi ». */
@HiltWorker
internal class DiscoveryWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val discovery: RecipeDiscovery,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        discovery.refresh(WEEKLY_RECIPES)
        return Result.success()
    }
}
