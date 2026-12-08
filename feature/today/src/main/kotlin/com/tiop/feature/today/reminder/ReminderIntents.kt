package com.tiop.feature.today.reminder

import android.app.PendingIntent
import android.content.Context
import android.content.Intent

private const val EXTRA_TARGET = "com.tiop.reminder.target"
private const val EXTRA_DISH = "com.tiop.reminder.dish"
private const val TARGET_MORNING = "morning"
private const val TARGET_TODAY = "today"
private const val TARGET_RECIPE = "recipe"
private const val TARGET_LOG_MEAL = "log_meal"

/** Returns where the [intent] that opened the app asks to go, or `null` when it does not come from a reminder. */
fun reminderTargetOf(intent: Intent?): ReminderTarget? = when (intent?.getStringExtra(EXTRA_TARGET)) {
    TARGET_MORNING -> ReminderTarget.Morning
    TARGET_TODAY -> ReminderTarget.Today
    TARGET_LOG_MEAL -> ReminderTarget.LogMeal
    TARGET_RECIPE -> intent.getStringExtra(EXTRA_DISH)?.let { ReminderTarget.Recipe(it) }
    else -> null
}

/**
 * Returns what opens the app at the [target] from a notification; [requestCode] tells the intents of one
 * notification apart.
 */
internal fun openAppIntent(context: Context, target: ReminderTarget, requestCode: Int): PendingIntent {
    // The app's own launch intent: a feature does not know the activity of the app.
    val launch = checkNotNull(context.packageManager.getLaunchIntentForPackage(context.packageName))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        .putExtra(
            EXTRA_TARGET,
            when (target) {
                ReminderTarget.Morning -> TARGET_MORNING
                ReminderTarget.Today -> TARGET_TODAY
                ReminderTarget.LogMeal -> TARGET_LOG_MEAL
                is ReminderTarget.Recipe -> TARGET_RECIPE
            },
        )
    if (target is ReminderTarget.Recipe) launch.putExtra(EXTRA_DISH, target.dishId)
    return PendingIntent.getActivity(
        context,
        requestCode,
        launch,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}
