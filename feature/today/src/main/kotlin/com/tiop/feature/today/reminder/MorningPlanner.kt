package com.tiop.feature.today.reminder

import java.time.LocalDate

/** Decides whether the morning question is worth asking. */
internal interface MorningPlanner {
    /** Returns whether to ask « Il y a quelque chose à manger aujourd'hui ? » on [today]. */
    suspend fun shouldAsk(today: LocalDate): Boolean
}
