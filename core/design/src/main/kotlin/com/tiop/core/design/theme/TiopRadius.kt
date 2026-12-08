package com.tiop.core.design.theme

import androidx.compose.ui.unit.dp

/** Corner radii of the design system. Pills and chips use `CircleShape`. */
object TiopRadius {
    /** Badges, chips, small inputs. */
    val small = 8.dp

    /** Cards, buttons, sheets: the default corner. */
    val medium = 16.dp

    /** The suggestion card and large hero surfaces. */
    val large = 24.dp
}
