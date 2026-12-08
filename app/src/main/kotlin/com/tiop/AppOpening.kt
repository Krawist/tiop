package com.tiop

import com.tiop.feature.recipes.importing.ImportRequest
import com.tiop.feature.today.reminder.ReminderTarget

/**
 * What the app is asked to open when it starts or comes back: from a notification, or from another app that shares.
 *
 * @property reminder The screen a reminder or an import notification asks for; `null` for none.
 * @property shared What another app shared to import, a link or a photo; `null` for none.
 * @property file The address of a Tiop file a friend sent, opened with Tiop; `null` for none.
 */
internal data class AppOpening(val reminder: ReminderTarget?, val shared: ImportRequest?, val file: String?)
