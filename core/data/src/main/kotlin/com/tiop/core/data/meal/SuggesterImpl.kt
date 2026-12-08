package com.tiop.core.data.meal

import com.tiop.core.data.catalogue.ExclusionRepository
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.engine.suggest.SuggestionEngine
import com.tiop.core.engine.suggest.SuggestionInput
import com.tiop.core.engine.suggest.Suggestions
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Default implementation for [Suggester]. */
@Singleton
internal class SuggesterImpl @Inject constructor(
    private val candidates: CandidateReader,
    private val leftovers: LeftoverRepository,
    private val exclusions: ExclusionRepository,
    private val review: WeekReview,
    private val preferences: UserPreferencesRepository,
    private val engine: SuggestionEngine,
) : Suggester {
    override fun suggestions(date: LocalDate, minutes: Int?, available: List<String>): Flow<Suggestions?> {
        val week = combine(review.state, review.rhythm) { state, rhythm -> state to rhythm }
        val dishes = combine(candidates.candidates, candidates.buyOptions) { found, options -> found to options }
        return combine(
            dishes,
            leftovers.leftovers,
            exclusions.exclusions,
            week,
            preferences.baseCuisine,
        ) { (found, options), left, excluded, (state, rhythm), cuisine ->
            engine.suggest(
                SuggestionInput(
                    date = date,
                    candidates = found,
                    leftovers = left.filterNot { it.goodUntil.isBefore(date) },
                    exclusions = excluded,
                    week = state,
                    rhythm = rhythm.firstOrNull { it.weekday == date.dayOfWeek },
                    minutes = minutes,
                    cuisine = cuisine,
                    available = available,
                    buyOptions = options,
                ),
            )
        }
    }
}
