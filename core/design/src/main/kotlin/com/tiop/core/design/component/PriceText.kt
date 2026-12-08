package com.tiop.core.design.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.R
import java.text.NumberFormat

/** Returns a price in CFA francs as the user reads it, such as « 2 000 FCFA ». */
@Composable
@ReadOnlyComposable
fun priceText(fcfa: Int): String = stringResource(
    R.string.price_fcfa,
    NumberFormat.getIntegerInstance(LocalConfiguration.current.locales[0]).format(fcfa),
)
