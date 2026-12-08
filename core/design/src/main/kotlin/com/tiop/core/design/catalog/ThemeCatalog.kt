// A catalogue of example text, like a preview: its words are samples, not texts of the app.
@file:Suppress("HardcodedUiText")

package com.tiop.core.design.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.design.theme.accent
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val CatalogWidth = 360.dp
private val SwatchSize = 36.dp

/** Every token of the design system, the Classic style on the left and the Glass style on the right. */
@Preview(widthDp = 760, heightDp = 1100)
@Composable
private fun ThemeCatalogPreview() {
    Row {
        TiopStyle.entries.forEach { style ->
            TiopTheme(style = style) {
                GlassScreen(modifier = Modifier.width(CatalogWidth), background = { TiopBackdrop() }) {
                    Catalog(style = style)
                }
            }
        }
    }
}

/** Shows the colours, moods, statuses, type and a few surfaces, all in [style]. */
@Composable
private fun Catalog(style: TiopStyle) {
    val palette = TiopTheme.palette
    val type = TiopTheme.type
    Column(
        modifier = Modifier.padding(TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
    ) {
        Text(text = style.name, style = type.title, color = palette.ink)
        Section(title = "Palette") {
            Swatches(
                listOf(
                    palette.surface,
                    palette.surfaceRaised,
                    palette.line,
                    palette.ink,
                    palette.inkMuted,
                    palette.terracotta,
                    palette.terracottaStrong,
                ),
            )
        }
        Section(title = "Humeurs : fill, soft, ink") {
            Mood.entries.forEach { mood ->
                val accent = palette.accent(mood)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = mood.name, style = type.label, color = palette.ink, modifier = Modifier.width(96.dp))
                    Swatches(listOf(accent.fill, accent.soft, accent.ink))
                }
            }
        }
        Section(title = "Statuts") {
            NutrientStatus.entries.forEach { status ->
                val colors = TiopTheme.statusColors(status)
                Box(
                    modifier = Modifier
                        .background(colors.background, CircleShape)
                        .padding(horizontal = TiopSpacing.space3, vertical = TiopSpacing.space1),
                ) {
                    Text(text = status.name, style = type.label, color = colors.text)
                }
            }
        }
        Section(title = "Texte") {
            Text(text = "Display 34", style = type.display, color = palette.ink)
            Text(text = "Title 24", style = type.title, color = palette.ink)
            Text(text = "Headline 20", style = type.headline, color = palette.ink)
            Text(text = "Body 16, le texte que l'on lit.", style = type.body, color = palette.ink)
            Text(text = "Caption 12, secondaire.", style = type.caption, color = TiopTheme.inkMuted)
        }
        TiopCard {
            TiopListRow(label = "Prénom", value = "Krawist")
            TiopListRow(label = "Style d'affichage", value = style.name, last = true)
        }
        TiopPrimaryButton(text = "C'est parti", onClick = {})
    }
}

/** Shows a section [title] above its [content]. */
@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        Text(text = title, style = TiopTheme.type.label, color = TiopTheme.inkMuted)
        content()
    }
}

/** Shows one rounded square per colour of [colors], in a row. */
@Composable
private fun Swatches(colors: List<Color>) {
    Row(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space1)) {
        colors.forEach { color ->
            Box(
                modifier = Modifier
                    .size(SwatchSize)
                    .background(color, RoundedCornerShape(TiopRadius.small))
                    .border(1.dp, TiopTheme.palette.line, RoundedCornerShape(TiopRadius.small)),
            )
        }
    }
}
