package com.tiop.feature.places

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import java.text.NumberFormat

/** Returns a price in CFA francs as the user reads it, such as « 2 000 FCFA ». */
@Composable
@ReadOnlyComposable
internal fun priceText(fcfa: Int): String = stringResource(
    R.string.places_price,
    NumberFormat.getIntegerInstance(LocalConfiguration.current.locales[0]).format(fcfa),
)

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
