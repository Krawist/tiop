package com.tiop.core.data.preferences

import com.tiop.core.engine.model.CoachTip
import kotlinx.coroutines.flow.Flow

/** Remembers the tips Tiop has already shown, so that each shows once. */
interface CoachTipRepository {
    /** The tips already shown. */
    val shown: Flow<Set<CoachTip>>

    /** Remembers that the [tip] was shown. */
    suspend fun markShown(tip: CoachTip)
}
