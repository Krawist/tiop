package com.tiop.core.design.nutrition

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.theme.StatusColors
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val TileGap = 8.dp
private val TilePadding = 12.dp
private val TileRowGap = 6.dp
private val IconSize = 14.dp
private val UnitGap = 3.dp

/**
 * The four main figures of a dish or a day in a 2 × 2 grid: [energy], [protein], [carbohydrates] and [fat]. Each tile
 * takes the colours of its status. The whole grid is one touch target, which opens the nutrition page.
 */
@Composable
fun TiopNutritionSummary(
    energy: NutrientFigure,
    protein: NutrientFigure,
    carbohydrates: NutrientFigure,
    fat: NutrientFigure,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val figures = listOf(energy, protein, carbohydrates, fat)
    val description = figures.map { figure ->
        listOfNotNull(
            figure.name,
            spokenAmount(amount = figure.amount, unit = figure.unit),
            figure.status?.let { statusWord(it).lowercase() },
        ).joinToString(separator = ", ")
    }.joinToString(separator = ". ")
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(TiopRadius.medium))
            .tiopClickable(onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = description
                role = Role.Button
            },
        verticalArrangement = Arrangement.spacedBy(TileGap),
    ) {
        figures.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(TileGap)) {
                pair.forEach { NutritionTile(figure = it, modifier = Modifier.weight(1f)) }
            }
        }
    }
}

/** Draws one [figure] as a tile: its name and status icon, its amount, its bar and its status with its zone. */
@Composable
private fun NutritionTile(figure: NutrientFigure, modifier: Modifier = Modifier) {
    val type = TiopTheme.type
    val colors = figure.status?.let { TiopTheme.statusColors(it) } ?: unknownStatusColors()
    Column(
        modifier = modifier
            .background(colors.background, RoundedCornerShape(TiopRadius.medium))
            .padding(TilePadding),
        verticalArrangement = Arrangement.spacedBy(TileRowGap),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = figure.name, style = type.pill, color = colors.text, modifier = Modifier.weight(1f))
            figure.status?.let {
                Icon(
                    painter = painterResource(statusIcon(it)),
                    contentDescription = null,
                    tint = colors.text,
                    modifier = Modifier.size(IconSize),
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(UnitGap), verticalAlignment = Alignment.Bottom) {
            Text(
                text = amountNumber(figure.amount),
                style = type.figure,
                color = TiopTheme.palette.ink,
                modifier = Modifier.alignByBaseline(),
            )
            Text(
                text = stringResource(figure.unit.symbol),
                style = type.subtitle,
                color = TiopTheme.palette.ink,
                modifier = Modifier.alignByBaseline(),
            )
        }
        figure.zone?.let {
            TiopNutrientBar(
                amount = figure.amount,
                zone = it,
                status = figure.status,
                height = NutrientBarTileHeight,
            )
        }
        tileFooter(figure)?.let { Text(text = it, style = type.tab, color = colors.text) }
    }
}

/** Returns the colours of a tile without a status: the surface of the style, with muted text. */
@Composable
private fun unknownStatusColors(): StatusColors {
    val palette = TiopTheme.palette
    val background = if (TiopTheme.style == TiopStyle.Glass) palette.glass else palette.surfaceRaised
    return StatusColors(background = background, text = TiopTheme.inkMuted, strong = TiopTheme.inkMuted)
}

/** Returns the line under a tile's bar, such as « Bon · 2 250–2 750 kcal », or `null` when there is nothing to say. */
@Composable
private fun tileFooter(figure: NutrientFigure): String? {
    val status = figure.status?.let { statusWord(it) }
    val range = figure.zone?.let { zoneRange(zone = it, unit = figure.unit) }
    return when {
        status != null && range != null -> stringResource(R.string.nutrient_tile_footer, status, range)
        else -> status ?: range
    }
}

@Preview
@Composable
private fun TiopNutritionSummaryPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopNutritionSummary(
                energy = NutrientFigure(
                    name = "Énergie",
                    amount = 2_280.0,
                    unit = NutrientUnit.Kilocalorie,
                    zone = NutrientZone(min = 2_250.0, max = 2_750.0),
                    status = NutrientStatus.Good,
                ),
                protein = NutrientFigure(
                    name = "Protéines",
                    amount = 78.0,
                    unit = NutrientUnit.Gram,
                    zone = NutrientZone(min = 86.0, max = 158.0),
                    status = NutrientStatus.NotEnough,
                ),
                carbohydrates = NutrientFigure(
                    name = "Glucides",
                    amount = 240.0,
                    unit = NutrientUnit.Gram,
                    zone = NutrientZone(min = 281.0, max = 375.0),
                    status = NutrientStatus.NotEnough,
                ),
                fat = NutrientFigure(
                    name = "Lipides",
                    amount = 112.0,
                    unit = NutrientUnit.Gram,
                    zone = NutrientZone(min = 56.0, max = 97.0),
                    status = NutrientStatus.Excess,
                ),
                onClick = {},
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
