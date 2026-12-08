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
import com.tiop.feature.recipes.importing.importedDishOf
import com.tiop.feature.recipes.importing.sharedFileOf
import com.tiop.feature.recipes.importing.sharedImportOf
import com.tiop.feature.today.reminder.ReminderTarget
import com.tiop.feature.today.reminder.dismissReminders
import com.tiop.feature.today.reminder.reminderTargetOf
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
internal class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // The launch screen stays until the preferences are read, so the first screen appears whole.
        installSplashScreen().setKeepOnScreenCondition { viewModel.uiState.value is MainUiState.Loading }
        super.onCreate(savedInstanceState)
        // Read once, after super.onCreate (the view model needs the activity created): an activity created again,
        // such as after turning the phone, keeps the target in its view model.
        if (savedInstanceState == null) openReminder(intent)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val opening by viewModel.opening.collectAsStateWithLifecycle()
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
                    opening = opening,
                    onOpened = viewModel::onOpened,
                )
            }
        }
    }

    // The activity is single task: a notification tapped while the app runs comes here.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openReminder(intent)
    }

    /**
     * Asks to open what the [intent] asks for: the screen of a reminder, which takes the reminders away, the recipe of
     * an import notification, or the import of what another app shared.
     */
    private fun openReminder(intent: Intent) {
        reminderTargetOf(intent)?.let {
            viewModel.onReminder(it)
            dismissReminders(this)
        }
        importedDishOf(intent)?.let { viewModel.onReminder(ReminderTarget.Recipe(it)) }
        // A Tiop file comes first: it is shared as a file, never as a link or a photo.
        sharedFileOf(intent)?.let(viewModel::onFile) ?: sharedImportOf(intent)?.let(viewModel::onShared)
    }
}
