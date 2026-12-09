package com.tiop.core.design.nutrition

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

/** Height of the bar of a nutrient row. */
val NutrientBarHeight = 8.dp

/** Height of the bar of a nutrition tile. */
val NutrientBarTileHeight = 6.dp

/** Height of the bar of a nutrient's sheet. */
val NutrientBarSheetHeight = 10.dp

// The good zone is a band of green at 22 %.
private const val ZONE_ALPHA = 0.22f

/**
 * Bar of a nutrient: the good [zone] as a green band, and the [amount] filled from zero in the strong colour of its
 * [status]. The scale ends at 1.2 times the maximum, or 1.8 times the minimum when there is no useful maximum. Nothing
 * is drawn when the zone has no bound.
 *
 * @param limit Whether the nutrient is one to limit, whose zone starts at zero.
 */
@Composable
fun TiopNutrientBar(
    amount: Double?,
    zone: NutrientZone,
    status: NutrientStatus?,
    modifier: Modifier = Modifier,
    limit: Boolean = false,
    height: Dp = NutrientBarHeight,
) {
    val palette = TiopTheme.palette
    val track = if (TiopTheme.style == TiopStyle.Glass) palette.glassTrack else palette.track
    val zoneColor = palette.green.copy(alpha = ZONE_ALPHA)
    val fillColor = status?.let { TiopTheme.statusColors(it).strong } ?: TiopTheme.inkMuted
    barFractions(amount = amount, zone = zone, limit = limit)?.let { fractions ->
        Canvas(modifier = modifier.fillMaxWidth().height(height).clip(CircleShape)) {
            drawRect(color = track)
            drawRect(
                color = zoneColor,
                topLeft = Offset(x = size.width * fractions.zoneStart, y = 0f),
                size = Size(width = size.width * (fractions.zoneEnd - fractions.zoneStart), height = size.height),
            )
            drawRoundRect(
                color = fillColor,
                size = Size(width = size.width * fractions.fill, height = size.height),
                cornerRadius = CornerRadius(size.height / 2),
            )
        }
    }
}

@Preview
@Composable
private fun TiopNutrientBarPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            Column(
                modifier = Modifier.padding(TiopSpacing.space4),
                verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
            ) {
                val zone = NutrientZone(min = 86.0, max = 158.0)
                TiopNutrientBar(amount = 40.0, zone = zone, status = NutrientStatus.NotEnough)
                TiopNutrientBar(amount = 110.0, zone = zone, status = NutrientStatus.Good)
                TiopNutrientBar(amount = 175.0, zone = zone, status = NutrientStatus.Excess)
            }
        }
    }
}
