package com.tiop.core.data.meal

import com.tiop.core.engine.week.BalanceRules
import com.tiop.core.engine.week.RhythmRules
import com.tiop.core.engine.week.WeekJudge
import javax.inject.Inject

/**
 * The judges of the logged meals, together.
 *
 * @property balance Tells what a dish brings: green vegetables, protein.
 * @property week Judges the week against the balance rules.
 * @property rhythm Learns how the user eats on each day of the week.
 */
internal class WeekJudges @Inject constructor(val balance: BalanceRules, val week: WeekJudge, val rhythm: RhythmRules)
