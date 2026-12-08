package com.tiop.feature.recipes.importing

import com.tiop.core.data.importing.ImportOutcome
import com.tiop.core.data.importing.ImportStep

/**
 * Where an import running in the background stands.
 *
 * @property reached The steps reached so far, in order.
 * @property outcome How it ended; `null` while it runs.
 */
internal data class ImportProgress(val reached: List<ImportStep>, val outcome: ImportOutcome?)
