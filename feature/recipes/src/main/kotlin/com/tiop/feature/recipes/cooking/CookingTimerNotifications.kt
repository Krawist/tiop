package com.tiop.feature.recipes.cooking

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.tiop.feature.recipes.R

/** The two channels of the cooking timer and the notifications they carry. */
internal object CookingTimerNotifications {
    const val RING_CHANNEL = "cooking_timer_ring"
    const val COUNTDOWN_CHANNEL = "cooking_timer_countdown"
    const val RING_ID = 4_201
    const val COUNTDOWN_ID = 4_202

    /** Creates the channels of the timer in the [context], if they are not there yet. */
    fun createChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val ring = NotificationChannel(
            RING_CHANNEL,
            context.getString(R.string.cooking_channel_ring),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build(),
            )
            enableVibration(true)
        }
        val countdown = NotificationChannel(
            COUNTDOWN_CHANNEL,
            context.getString(R.string.cooking_channel_countdown),
            NotificationManager.IMPORTANCE_LOW,
        )
        manager.createNotificationChannels(listOf(ring, countdown))
    }

    /** Posts in the [context] the notification that says the timer of [dishName] is over. */
    fun ring(context: Context, dishName: String) {
        createChannels(context)
        val notification = NotificationCompat.Builder(context, RING_CHANNEL)
            .setSmallIcon(R.drawable.ic_notification_timer)
            .setContentTitle(context.getString(R.string.cooking_timer_done))
            .setContentText(dishName)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        notify(context = context, id = RING_ID, notification = notification)
        NotificationManagerCompat.from(context).cancel(COUNTDOWN_ID)
    }

    /** Posts the [notification] of [id] in the [context], unless the user refused notifications. */
    fun notify(context: Context, id: Int, notification: android.app.Notification) {
        val manager = NotificationManagerCompat.from(context)
        if (manager.areNotificationsEnabled()) {
            // Checked just above: without the permission, notifications are not enabled.
            @Suppress("MissingPermission")
            manager.notify(id, notification)
        }
    }
}
