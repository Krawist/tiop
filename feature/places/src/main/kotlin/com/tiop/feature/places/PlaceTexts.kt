package com.tiop.feature.places

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.priceText

/**
 * Returns how far a place is and whether it is open, such as « 5 min · ouvert »; each part is left out when
 * unknown ([minutes] or [open] `null`).
 */
@Composable
@ReadOnlyComposable
internal fun placeMeta(minutes: Int?, open: Boolean?): String = listOfNotNull(
    minutes?.let { stringResource(R.string.places_minutes, it) },
    open?.let { stringResource(if (it) R.string.places_open else R.string.places_closed) },
).joinToString(" · ")

/** Returns what a place sells, such as « Poisson braisé, folong · environ 2 000 FCFA »; empty for nothing. */
@Composable
@ReadOnlyComposable
internal fun dishesText(place: ShownPlace): String {
    val names = place.dishes.joinToString(", ")
    return place.priceFcfa?.let { stringResource(R.string.places_dishes_price, names, priceText(it)) } ?: names
}
