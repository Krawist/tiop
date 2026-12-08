package com.tiop.feature.today.reminder

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.tiop.feature.today.R

/** The channel of the reminders and the two notifications it carries: the morning question and the suggestion. */
internal object ReminderNotifications {
    private const val CHANNEL = "reminders"
    const val MORNING_ID = 4_301
    private const val MEAL_ID = 4_302

    // The intents of one notification need their own request codes, or Android merges them.
    private const val REQUEST_MORNING_OPEN = 1
    private const val REQUEST_MORNING_NO = 2
    private const val REQUEST_MEAL_OPEN = 3
    private const val REQUEST_MEAL_OK = 4
    private const val REQUEST_MEAL_OTHER = 5

    /** Posts in the [context] « Il y a quelque chose à manger aujourd'hui ? » with « Oui » and « Non ». */
    fun showMorning(context: Context) {
        val no = PendingIntent.getBroadcast(
            context,
            REQUEST_MORNING_NO,
            Intent(context, MorningAnswerReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val open = openAppIntent(context = context, target = ReminderTarget.Morning, requestCode = REQUEST_MORNING_OPEN)
        val notification = builder(context)
            .setContentTitle(context.getString(R.string.morning_title))
            .setContentText(context.getString(R.string.morning_notification_text))
            .setContentIntent(open)
            .addAction(0, context.getString(R.string.morning_yes), open)
            .addAction(0, context.getString(R.string.morning_no), no)
            .build()
        notify(context = context, id = MORNING_ID, notification = notification)
    }

    /**
     * Posts in the [context] the dish suggested before the meal, its [title] and [text], with « Ok », which opens the
     * [ok] target, and « Autre chose ».
     */
    fun showMeal(context: Context, title: String, text: String, ok: ReminderTarget) {
        val today = openAppIntent(context = context, target = ReminderTarget.Today, requestCode = REQUEST_MEAL_OPEN)
        val notification = builder(context)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(today)
            .addAction(
                0,
                context.getString(R.string.meal_notification_ok),
                openAppIntent(context = context, target = ok, requestCode = REQUEST_MEAL_OK),
            )
            .addAction(
                0,
                context.getString(R.string.today_other),
                openAppIntent(context = context, target = ReminderTarget.Today, requestCode = REQUEST_MEAL_OTHER),
            )
            .build()
        notify(context = context, id = MEAL_ID, notification = notification)
    }

    /** Takes both reminders away in the [context]: their buttons open the app, which does not close them. */
    fun dismissAll(context: Context) {
        NotificationManagerCompat.from(context).apply {
            cancel(MORNING_ID)
            cancel(MEAL_ID)
        }
    }

    /** Returns a notification of the reminders' channel, created in the [context] if it is not there yet. */
    private fun builder(context: Context): NotificationCompat.Builder {
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(
                CHANNEL,
                context.getString(R.string.reminder_channel),
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
        return NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification_reminder)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
    }

    /** Posts the [notification] of [id] in the [context], unless the user refused notifications. */
    private fun notify(context: Context, id: Int, notification: Notification) {
        val manager = NotificationManagerCompat.from(context)
        if (manager.areNotificationsEnabled()) {
            // Checked just above: without the permission, notifications are not enabled.
            @Suppress("MissingPermission")
            manager.notify(id, notification)
        }
    }
}
