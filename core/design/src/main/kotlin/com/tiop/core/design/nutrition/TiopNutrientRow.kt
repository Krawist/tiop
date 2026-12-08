package com.tiop.core.design.nutrition

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val RowGap = 6.dp
private val DividerWidth = 1.dp

// On glass, the divider is ink at 8 % so that the backdrop shows through it.
private const val GLASS_DIVIDER_ALPHA = 0.08f

/**
 * One nutrient in a [TiopCard]: its name, amount and status pill, its bar, then its good zone in words. The whole row
 * is one touch target, which opens the nutrient's sheet. TalkBack reads it as one sentence, such as « Protéines,
 * 78 grammes, pas assez, bon entre 86 et 158 ».
 *
 * @param limit Whether the nutrient is one to limit (salt, added sugars): its zone starts at zero and reads « Bon
 *   jusqu'à 5 g ».
 * @param last Whether it is the last row of its card, with no divider under it.
 */
@Composable
fun TiopNutrientRow(
    figure: NutrientFigure,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    limit: Boolean = false,
    last: Boolean = false,
) {
    val palette = TiopTheme.palette
    val type = TiopTheme.type
    val zone = figure.zone
    val description = listOfNotNull(
        figure.name,
        spokenAmount(amount = figure.amount, unit = figure.unit),
        figure.status?.let { statusWord(it).lowercase() },
        zone?.let { zoneSentence(zone = it, unit = figure.unit, limit = limit, withUnit = false).lowercase() },
    ).joinToString(separator = ", ")
    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .clearAndSetSemantics {
                    contentDescription = description
                    role = Role.Button
                }
                .padding(vertical = TiopSpacing.space3),
            verticalArrangement = Arrangement.spacedBy(RowGap),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = figure.name, style = type.row, color = palette.ink, modifier = Modifier.weight(1f))
                Text(
                    text = amountText(amount = figure.amount, unit = figure.unit),
                    style = type.rowValue,
                    color = palette.ink,
                )
                figure.status?.let { TiopStatusPill(status = it) }
            }
            zone?.let {
                TiopNutrientBar(amount = figure.amount, zone = it, status = figure.status, limit = limit)
                Text(
                    text = zoneSentence(zone = it, unit = figure.unit, limit = limit),
                    style = type.caption,
                    color = TiopTheme.inkMuted,
                )
            }
        }
        if (!last) {
            val divider = if (TiopTheme.style == TiopStyle.Glass) {
                palette.ink.copy(alpha = GLASS_DIVIDER_ALPHA)
            } else {
                palette.line
            }
            HorizontalDivider(thickness = DividerWidth, color = divider)
        }
    }
}

@Preview
@Composable
private fun TiopNutrientRowPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            Column(
                modifier = Modifier.padding(TiopSpacing.space4),
                verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
            ) {
                TiopCard {
                    TiopNutrientRow(
                        figure = NutrientFigure(
                            name = "Calcium",
                            amount = 520.0,
                            unit = NutrientUnit.Milligram,
                            zone = NutrientZone(min = 1_000.0, max = 2_500.0),
                            status = NutrientStatus.NotEnough,
                        ),
                        onClick = {},
                    )
                    TiopNutrientRow(
                        figure = NutrientFigure(
                            name = "Fibres",
                            amount = null,
                            unit = NutrientUnit.Gram,
                            zone = NutrientZone(min = 25.0, max = 70.0),
                            status = null,
                        ),
                        onClick = {},
                        last = true,
                    )
                }
                TiopCard {
                    TiopNutrientRow(
                        figure = NutrientFigure(
                            name = "Sel",
                            amount = 6.2,
                            unit = NutrientUnit.Gram,
                            zone = NutrientZone(min = null, max = 5.0),
                            status = NutrientStatus.Excess,
                        ),
                        onClick = {},
                        limit = true,
                        last = true,
                    )
                }
            }
        }
    }
}
