package com.tiop

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.TiopStyle
import com.tiop.feature.today.reminder.ReminderTarget
import com.tiop.feature.today.reminder.dismissReminders
import com.tiop.feature.today.reminder.reminderTargetOf
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
internal class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    // Where a reminder notification asks to go; read once, so that turning the phone does not open it again.
    private val reminderTarget = MutableStateFlow<ReminderTarget?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) openReminder(intent)
        // The launch screen stays until the preferences are read, so the first screen appears whole.
        installSplashScreen().setKeepOnScreenCondition { viewModel.uiState.value is MainUiState.Loading }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val target by reminderTarget.collectAsStateWithLifecycle()
            // A new style recomposes every screen at once, without restarting the activity.
            val ready = uiState as? MainUiState.Ready
            TiopTheme(
                style = ready?.style ?: TiopStyle.Classic,
                mood = ready?.mood ?: Mood.Neutral,
                glassBlur = (application as TiopApplication).glassBlur,
            ) {
                TiopApp(
                    uiState = uiState,
                    onOnboardingCompleted = viewModel::onOnboardingCompleted,
                    reminderTarget = target,
                    onReminderOpened = { reminderTarget.value = null },
                )
            }
        }
    }

    // The activity is single task: a notification tapped while the app runs comes here.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openReminder(intent)
    }

    /** Asks to open the screen of the reminder that sent the [intent], if any, and takes the reminders away. */
    private fun openReminder(intent: Intent) {
        reminderTargetOf(intent)?.let {
            reminderTarget.value = it
            dismissReminders(this)
        }
    }
}
