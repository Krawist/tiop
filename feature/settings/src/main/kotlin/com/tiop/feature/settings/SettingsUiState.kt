package com.tiop.feature.settings

import com.tiop.core.engine.model.TiopStyle

/**
 * What « Réglages » shows.
 *
 * @property style The display style the user chose; `null` while it loads.
 */
internal data class SettingsUiState(val style: TiopStyle?)
