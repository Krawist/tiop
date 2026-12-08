package com.tiop.feature.settings

/**
 * What « Réglages » opens.
 *
 * @property onBack Leaves Réglages.
 * @property onOpenHealth Opens « Santé et nutrition ».
 * @property onOpenExclusions Opens « Jamais dans mes plats ».
 * @property onOpenReminders Opens « Rappels ».
 */
internal data class SettingsLinks(
    val onBack: () -> Unit,
    val onOpenHealth: () -> Unit,
    val onOpenExclusions: () -> Unit,
    val onOpenReminders: () -> Unit,
)
