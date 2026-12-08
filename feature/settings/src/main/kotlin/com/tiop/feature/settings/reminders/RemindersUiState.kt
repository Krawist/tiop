package com.tiop.feature.settings.reminders

import java.time.LocalTime

/**
 * What « Rappels » shows.
 *
 * @property morning The time of the morning question; `null` while it loads.
 * @property meal The time of the suggestion before the meal the user set; `null` when Tiop learns it.
 */
internal data class RemindersUiState(val morning: LocalTime?, val meal: LocalTime?)
