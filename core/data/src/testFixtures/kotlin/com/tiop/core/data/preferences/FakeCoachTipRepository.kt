package com.tiop.core.data.preferences

import com.tiop.core.engine.model.CoachTip
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** A [CoachTipRepository] in memory, for other modules' tests. */
class FakeCoachTipRepository : CoachTipRepository {
    override val shown = MutableStateFlow<Set<CoachTip>>(emptySet())

    override suspend fun markShown(tip: CoachTip) {
        shown.update { it + tip }
    }
}
