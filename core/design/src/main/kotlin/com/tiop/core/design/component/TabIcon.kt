package com.tiop.core.design.component

/**
 * The two-tone icon of a [TiopBottomBar] tab, drawn on a 24 × 24 grid: an outline when the tab is at rest, a filled
 * shape when it is selected.
 *
 * @property shape The path of the shape, as in an SVG `d` attribute: outlined at rest, filled when selected.
 * @property line The path of the details drawn over the shape, in the colour of the capsule when selected.
 */
data class TabIcon(val shape: String, val line: String)
