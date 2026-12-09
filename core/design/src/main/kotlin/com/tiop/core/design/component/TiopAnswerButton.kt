package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.tiopSelectable
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

private val AnswerHeight = 48.dp
private val SelectedBorder = 2.dp

/**
 * One answer to a question Tiop asks, such as « Oui, ndolé »: a 48 dp button. The [selected] one is green with a
 * 2 dp border; the others are on the surface of the style.
 */
@Composable
fun TiopAnswerButton(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val palette = TiopTheme.palette
    val shape = RoundedCornerShape(TiopRadius.medium)
    val select = Modifier.tiopSelectable(selected = selected, role = Role.RadioButton, onClick = onClick)
    val label = @Composable {
        Text(
            text = text,
            style = if (selected) TiopTheme.type.rowStrong else TiopTheme.type.row,
            color = if (selected) palette.greenInk else palette.ink,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = TiopSpacing.space2),
        )
    }
    if (selected) {
        Box(
            modifier = modifier
                .height(AnswerHeight)
                .clip(shape)
                .background(palette.greenSoft)
                .border(SelectedBorder, palette.green, shape)
                .then(select),
            contentAlignment = Alignment.Center,
        ) { label() }
    } else {
        GlassSurface(shape = shape, modifier = modifier.height(AnswerHeight), blur = false, interaction = select) {
            Box(modifier = Modifier.fillMaxWidth().height(AnswerHeight), contentAlignment = Alignment.Center) {
                label()
            }
        }
    }
}

@Preview
@Composable
private fun TiopAnswerButtonPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            Row(
                modifier = Modifier.padding(TiopSpacing.space4),
                horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
            ) {
                TiopAnswerButton(text = "Oui, ndolé", selected = true, onClick = {}, modifier = Modifier.weight(1f))
                TiopAnswerButton(text = "Non, c'est de l'eru", selected = false, onClick = {
                }, modifier = Modifier.weight(1f))
            }
        }
    }
}
