package com.tiop.core.design.theme

import androidx.compose.ui.unit.dp

/** Spacing of the design system, on a 4 dp base; each value is named after its token (`space-4` is [space4]). */
object TiopSpacing {
    /** Between an icon and its label. */
    val space1 = 4.dp

    /** Between chips and badges. */
    val space2 = 8.dp

    /** Inside compact rows. */
    val space3 = 12.dp

    /** Card padding and side margins of the screens. */
    val space4 = 16.dp

    /** Padding of the large cards, such as the suggestion card. */
    val space5 = 20.dp

    /** Between cards and sections. */
    val space6 = 24.dp

    /** Around the mascot and hero areas. */
    val space8 = 32.dp

    /** Smallest touch target: what can be tapped is at least this size. */
    val touchTarget = 44.dp

    /** Room left under the content of a tab, so that it scrolls clear of the floating bottom bar. */
    val bottomBarClearance = 112.dp
}
