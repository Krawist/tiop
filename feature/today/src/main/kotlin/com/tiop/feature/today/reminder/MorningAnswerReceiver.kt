package com.tiop.feature.today.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.tiop.core.data.meal.MorningAnswerRepository
import com.tiop.core.engine.meal.MorningAnswer
import dagger.hilt.android.AndroidEntryPoint
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Saves « Non » to the morning question, answered from its notification, and takes the notification away. */
@AndroidEntryPoint
internal class MorningAnswerReceiver : BroadcastReceiver() {
    @Inject
    lateinit var answers: MorningAnswerRepository

    @Inject
    lateinit var clock: Clock

    override fun onReceive(context: Context, intent: Intent) {
        NotificationManagerCompat.from(context).cancel(ReminderNotifications.MORNING_ID)
        // The answer is saved after onReceive returns: goAsync keeps the process alive until it is.
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                answers.save(date = LocalDate.now(clock), answer = MorningAnswer.Nothing)
            } finally {
                pending.finish()
            }
        }
    }
}
