package com.tiop.core.design.component

import androidx.annotation.DrawableRes

/**
 * One tab of the [TiopBottomBar].
 *
 * @property icon Drawable of the line icon, tinted by the bar.
 * @property label Name of the tab, shown under its icon.
 */
data class BottomBarTab(@param:DrawableRes val icon: Int, val label: String)
