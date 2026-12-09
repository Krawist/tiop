package com.tiop.core.data.pantry

import kotlinx.coroutines.flow.MutableStateFlow

/** A [RecipeInsightReader] that gives what the test sets, for other modules' tests. */
class FakeRecipeInsightReader : RecipeInsightReader {
    override val insights = MutableStateFlow<Map<String, RecipeInsight>>(emptyMap())
}
