package com.tiop.core.design.component

/**
 * One tab of the [TiopBottomBar].
 *
 * @property icon Its two-tone icon, such as [TabIcons.Today].
 * @property label Name of the tab, shown beside its icon when it is selected and read by TalkBack.
 */
data class BottomBarTab(val icon: TabIcon, val label: String)
