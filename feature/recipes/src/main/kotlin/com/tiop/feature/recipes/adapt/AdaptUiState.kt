package com.tiop.feature.recipes.adapt

import com.tiop.core.data.adapt.AdaptOutcome

/**
 * What the sheet « Adapter avec l'IA » shows.
 *
 * @property wish What the user types or says they want, such as « sans piment ».
 * @property running Whether the model is rewriting the recipe.
 * @property outcome How the latest adaptation ended; `null` before the first.
 */
internal data class AdaptUiState(val wish: String, val running: Boolean, val outcome: AdaptOutcome?)
