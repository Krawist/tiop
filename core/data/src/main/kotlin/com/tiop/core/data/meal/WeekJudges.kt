package com.tiop.core.data.meal

import com.tiop.core.engine.week.RhythmRules
import com.tiop.core.engine.week.WeekJudge
import javax.inject.Inject

/**
 * The two judges of the logged meals, together.
 *
 * @property week Judges the week against the balance rules.
 * @property rhythm Learns how the user eats on each day of the week.
 */
internal class WeekJudges @Inject constructor(val week: WeekJudge, val rhythm: RhythmRules)
