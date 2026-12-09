package com.tiop.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val RowPinSize = 28.dp

/**
 * A place in the list under the map, in its own card: its [number] as on its pin, its [name], what it sells
 * ([dishes]) and how far and whether it is open ([meta]). A place [toTry] is blue, with the tag [toTryLabel].
 * Touching the row opens the place with [onClick].
 */
@Composable
fun TiopPlaceRow(
    number: Int,
    name: String,
    dishes: String,
    meta: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    toTryLabel: String? = null,
) {
    TiopCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tiopClickable(role = Role.Button, onClick = onClick)
                .padding(TiopSpacing.space3),
            horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
            verticalAlignment = Alignment.Top,
        ) {
            TiopPlacePin(number = number, toTry = toTryLabel != null, size = RowPinSize)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = name,
                        style = TiopTheme.type.rowStrong,
                        color = TiopTheme.palette.ink,
                        modifier = Modifier.weight(1f),
                    )
                    toTryLabel?.let { TiopTag(text = it, tone = TagTone.Blue) }
                }
                if (dishes.isNotEmpty()) {
                    Text(text = dishes, style = TiopTheme.type.subtitle, color = TiopTheme.palette.ink)
                }
                Text(text = meta, style = TiopTheme.type.subtitle, color = TiopTheme.inkMuted)
            }
        }
    }
}

@Preview
@Composable
private fun TiopPlaceRowPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            Column(
                modifier = Modifier.padding(TiopSpacing.space4),
                verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
            ) {
                TiopPlaceRow(
                    number = 1,
                    name = "Chez Mama Rose",
                    dishes = "Poisson braisé, folong · environ 2 000 FCFA",
                    meta = "5 min · ouvert",
                    onClick = {},
                )
                TiopPlaceRow(
                    number = 3,
                    name = "Le coin d'Eru",
                    dishes = "",
                    meta = "14 min",
                    onClick = {},
                    toTryLabel = "À essayer",
                )
            }
        }
    }
}
