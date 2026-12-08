package com.tiop.feature.settings

/**
 * What « Réglages » opens.
 *
 * @property onOpenHealth Opens « Santé et nutrition ».
 * @property onOpenExclusions Opens « Jamais dans mes plats ».
 * @property onOpenReminders Opens « Rappels ».
 */
internal data class SettingsLinks(
    val onOpenHealth: () -> Unit,
    val onOpenExclusions: () -> Unit,
    val onOpenReminders: () -> Unit,
)
