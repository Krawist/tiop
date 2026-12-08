package com.tiop.core.design.nutrition

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.component.TiopBottomSheet
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import io.github.krawist.design.glass.GlassSurface

private val ChipHeight = 32.dp
private val SectionGap = 4.dp
private val ValueGap = 6.dp

/**
 * The sheet of one nutrient, opened from its row, in a fixed order: its name and status, its amount, its bar and what
 * is missing or exceeding, then « À quoi ça sert », « Ton besoin », « Où en trouver, par portion » and the estimation
 * margin, all written in [info].
 *
 * @param limit Whether the nutrient is one to limit, whose bar starts its zone at zero.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TiopNutrientInfoSheet(
    figure: NutrientFigure,
    info: NutrientInfo,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    limit: Boolean = false,
) {
    TiopBottomSheet(title = null, onDismiss = onDismiss, modifier = modifier) {
        NutrientInfoContent(figure = figure, info = info, limit = limit)
    }
}

/** Draws the content of a nutrient's sheet, from its name down to the estimation margin. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun NutrientInfoContent(figure: NutrientFigure, info: NutrientInfo, limit: Boolean) {
    val palette = TiopTheme.palette
    val type = TiopTheme.type
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = figure.name,
                style = type.title,
                color = palette.ink,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            figure.status?.let { TiopStatusPill(status = it, large = true) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(ValueGap)) {
            Row(horizontalArrangement = Arrangement.spacedBy(ValueGap)) {
                Text(
                    text = amountText(amount = figure.amount, unit = figure.unit),
                    style = type.figureLarge,
                    color = palette.ink,
                    modifier = Modifier.alignByBaseline(),
                )
                Text(
                    text = info.period,
                    style = type.bodySmall,
                    color = TiopTheme.inkMuted,
                    modifier = Modifier.alignByBaseline(),
                )
            }
            figure.zone?.let {
                TiopNutrientBar(
                    amount = figure.amount,
                    zone = it,
                    status = figure.status,
                    limit = limit,
                    height = NutrientBarSheetHeight,
                )
            }
            Text(text = info.zoneDetail, style = type.caption, color = TiopTheme.inkMuted)
        }
        InfoSection(title = stringResource(R.string.nutrient_info_purpose)) {
            Text(text = info.purpose, style = type.row, color = palette.ink)
        }
        InfoSection(title = stringResource(R.string.nutrient_info_need)) {
            Text(text = info.need, style = type.row, color = palette.ink)
        }
        InfoSection(title = stringResource(R.string.nutrient_info_sources)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
                verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
            ) {
                info.sources.forEach { SourceChip(text = it) }
            }
        }
        Text(text = stringResource(R.string.nutrient_info_margin), style = type.caption, color = TiopTheme.inkMuted)
    }
}

/** Draws a section [title] above its [content]. */
@Composable
private fun InfoSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(SectionGap)) {
        Text(
            text = title,
            style = TiopTheme.type.label,
            color = TiopTheme.inkMuted,
            modifier = Modifier.semantics { heading() },
        )
        content()
    }
}

/** Draws one source of a nutrient, such as « Poisson braisé · 40 g », as a chip that cannot be touched. */
@Composable
private fun SourceChip(text: String) {
    GlassSurface(shape = CircleShape, blur = false) {
        Box(
            modifier = Modifier.height(ChipHeight).padding(horizontal = TiopSpacing.space3),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = text, style = TiopTheme.type.bodySmall, color = TiopTheme.palette.ink)
        }
    }
}
