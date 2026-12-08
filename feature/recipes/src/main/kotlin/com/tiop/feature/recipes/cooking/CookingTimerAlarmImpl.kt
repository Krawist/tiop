package com.tiop.feature.recipes.cooking

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.tiop.feature.recipes.R
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/** Default implementation for [CookingTimerAlarm], on [AlarmManager] and notifications. */
@Singleton
internal class CookingTimerAlarmImpl @Inject constructor(@param:ApplicationContext private val context: Context) :
    CookingTimerAlarm {
    private val alarms = context.getSystemService(AlarmManager::class.java)

    override fun schedule(endAt: Instant, dishName: String) {
        val operation = ringIntent(dishName)
        // An exact alarm when Android allows it, always before Android 12; otherwise it may ring a little late.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endAt.toEpochMilli(), operation)
        } else {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endAt.toEpochMilli(), operation)
        }
    }

    override fun cancel() {
        alarms.cancel(ringIntent(dishName = ""))
        hideCountdown()
    }

    override fun showCountdown(endAt: Instant, dishName: String) {
        CookingTimerNotifications.createChannels(context)
        val notification = NotificationCompat.Builder(context, CookingTimerNotifications.COUNTDOWN_CHANNEL)
            .setSmallIcon(R.drawable.ic_notification_timer)
            .setContentTitle(dishName)
            .setContentText(context.getString(R.string.cooking_timer_running))
            .setWhen(endAt.toEpochMilli())
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setOngoing(true)
            .setSilent(true)
            .build()
        CookingTimerNotifications.notify(
            context = context,
            id = CookingTimerNotifications.COUNTDOWN_ID,
            notification = notification,
        )
    }

    override fun hideCountdown() {
        NotificationManagerCompat.from(context).cancel(CookingTimerNotifications.COUNTDOWN_ID)
    }

    /**
     * Returns the intent that rings the timer of [dishName]; the same one for every dish, so a new timer replaces the
     * last.
     */
    private fun ringIntent(dishName: String): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE,
        Intent(context, CookingTimerReceiver::class.java).putExtra(CookingTimerReceiver.EXTRA_DISH, dishName),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private companion object {
        const val REQUEST_CODE = 4_200
    }
}
