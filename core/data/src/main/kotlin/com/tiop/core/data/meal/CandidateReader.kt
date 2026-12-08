package com.tiop.core.data.meal

import com.tiop.core.engine.suggest.SuggestionCandidate
import kotlinx.coroutines.flow.Flow

/** Prepares the dishes of the catalogue for the suggestion: what each brings to the week, and its nutrition known. */
interface CandidateReader {
    /** Every dish the user did not remove, as a [SuggestionCandidate], again after each change of the catalogue. */
    val candidates: Flow<List<SuggestionCandidate>>
}
