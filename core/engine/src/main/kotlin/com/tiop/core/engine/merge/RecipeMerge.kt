package com.tiop.core.engine.merge

/**
 * Recipes found to be the same dish and merged into one, for the build report.
 *
 * @property primaryId The dish kept, the one with the most complete data.
 * @property mergedIds The dishes merged into it; their origins now follow the primary's.
 */
data class RecipeMerge(val primaryId: String, val mergedIds: List<String>)
