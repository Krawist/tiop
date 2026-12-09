package com.tiop.core.design.component

import androidx.annotation.DrawableRes

/**
 * One tile of [TiopActionTiles].
 *
 * @property icon Its line icon, drawn in green in a round badge.
 * @property label What it does, such as « Source ».
 * @property detail One line under the label, such as the name of the source; `null` for none.
 * @property onClick What touching it does.
 */
data class ActionTile(
    @param:DrawableRes val icon: Int,
    val label: String,
    val detail: String?,
    val onClick: () -> Unit,
)
