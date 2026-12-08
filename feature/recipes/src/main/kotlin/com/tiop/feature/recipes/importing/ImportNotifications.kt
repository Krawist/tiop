package com.tiop.feature.recipes.importing

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.tiop.feature.recipes.R

private const val CHANNEL = "imports"
private const val NOTIFICATION_ID = 4_401
private const val ACTION_OPEN = "com.tiop.import.OPEN"
private const val EXTRA_DISH = "dishId"

/** The notification that says an import is ready. */
internal object ImportNotifications {
    /** Posts in the [context] « Ta recette est prête » with the [text]; touching it opens the recipe [dishId]. */
    fun ready(context: Context, dishId: String, text: String) {
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(
                CHANNEL,
                context.getString(R.string.import_channel),
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
        // The activity of the app's launch intent: a feature does not know it. The intent gets its own action, so that
        // Android delivers it to the running app.
        val activity = checkNotNull(context.packageManager.getLaunchIntentForPackage(context.packageName)).component
        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(ACTION_OPEN).setComponent(activity).putExtra(EXTRA_DISH, dishId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification_timer)
            .setContentTitle(context.getString(R.string.import_ready_title))
            .setContentText(text)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        val manager = NotificationManagerCompat.from(context)
        if (manager.areNotificationsEnabled()) {
            // Checked just above: without the permission, notifications are not enabled.
            @Suppress("MissingPermission")
            manager.notify(NOTIFICATION_ID, notification)
        }
    }
}

/** Returns the recipe an import notification opens, read from the [intent] that opened the app; `null` for another. */
fun importedDishOf(intent: Intent?): String? = intent?.takeIf { it.action == ACTION_OPEN }?.getStringExtra(EXTRA_DISH)

/**
 * Returns what another app shared to Tiop in the [intent], a link or a photo; `null` when the intent shares nothing
 * Tiop can import.
 */
fun sharedImportOf(intent: Intent?): ImportRequest? = intent?.takeIf { it.action == Intent.ACTION_SEND }?.let { send ->
    val link = send.getStringExtra(Intent.EXTRA_TEXT)?.let { text -> Regex("""https?://\S+""").find(text)?.value }

    @Suppress("DEPRECATION")
    val image = (send.getParcelableExtra<android.net.Uri>(Intent.EXTRA_STREAM))?.toString()
    when {
        link != null -> ImportRequest(link = link, imageUri = null)
        image != null && send.type?.startsWith("image/") == true -> ImportRequest(link = null, imageUri = image)
        else -> null
    }
}

/**
 * Returns the address of the Tiop file another app opened or shared with Tiop, from the [intent]; `null` when it is
 * not a file.
 */
fun sharedFileOf(intent: Intent?): String? = intent?.let {
    val json = it.type == "application/json" || it.type == "application/octet-stream"
    when {
        it.action == Intent.ACTION_VIEW -> it.data?.toString()
        it.action == Intent.ACTION_SEND && json -> {
            @Suppress("DEPRECATION")
            it.getParcelableExtra<android.net.Uri>(Intent.EXTRA_STREAM)?.toString()
        }
        else -> null
    }
}
