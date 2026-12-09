package com.tiop.core.data.di

import com.tiop.core.engine.meal.PortionRules
import com.tiop.core.engine.meal.PortionRulesImpl
import com.tiop.core.engine.suggest.SuggestionEngine
import com.tiop.core.engine.suggest.SuggestionEngineImpl
import com.tiop.core.engine.tip.TipRules
import com.tiop.core.engine.tip.TipRulesImpl
import com.tiop.core.engine.week.BalanceRules
import com.tiop.core.engine.week.BalanceRulesImpl
import com.tiop.core.engine.week.RhythmRules
import com.tiop.core.engine.week.RhythmRulesImpl
import com.tiop.core.engine.week.WeekJudge
import com.tiop.core.engine.week.WeekJudgeImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Binds the rules of the meals and of the week, from `:core:engine`. */
@Module
@InstallIn(SingletonComponent::class)
internal interface WeekRulesModule {
    @Binds
    fun bindPortionRules(impl: PortionRulesImpl): PortionRules

    @Binds
    fun bindBalanceRules(impl: BalanceRulesImpl): BalanceRules

    @Binds
    fun bindWeekJudge(impl: WeekJudgeImpl): WeekJudge

    @Binds
    fun bindRhythmRules(impl: RhythmRulesImpl): RhythmRules

    @Binds
    fun bindSuggestionEngine(impl: SuggestionEngineImpl): SuggestionEngine

    @Binds
    fun bindTipRules(impl: TipRulesImpl): TipRules
}
