package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val PinSize = 32.dp
private val PinBorder = 3.dp
private val MeSize = 16.dp

/**
 * A place on the map: a round pin with its [number], as in the list under the map, terracotta for a place the user
 * knows and indigo for one [toTry]. [size] is 28 dp in a list row.
 */
@Composable
fun TiopPlacePin(number: Int, toTry: Boolean, modifier: Modifier = Modifier, size: Dp = PinSize) {
    val palette = TiopTheme.palette
    Box(
        modifier = modifier
            .size(size)
            .background(if (toTry) palette.indigo else palette.terracottaStrong, CircleShape)
            .border(PinBorder, Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = number.toString(), style = TiopTheme.type.label, color = palette.onTerracottaStrong)
    }
}

/** The user's own position on the map: an ink dot ringed in white. */
@Composable
fun TiopMapMe(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(MeSize)
            .background(TiopTheme.palette.ink, CircleShape)
            .border(PinBorder, Color.White, CircleShape),
    )
}

@Preview
@Composable
private fun TiopPlacePinPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            Row(modifier = Modifier.padding(TiopSpacing.space4)) {
                TiopPlacePin(number = 1, toTry = false)
                TiopPlacePin(number = 3, toTry = true)
                TiopMapMe()
            }
        }
    }
}
