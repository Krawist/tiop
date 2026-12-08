package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val NumberSize = 24.dp

/** The [steps] of a recipe, numbered: an ink 24 dp disc with the number, then the step in 15 sp. */
@Composable
fun TiopStepList(steps: List<String>, modifier: Modifier = Modifier) {
    val palette = TiopTheme.palette
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
        steps.forEachIndexed { index, step ->
            Row(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
                Box(
                    modifier = Modifier.size(NumberSize).background(palette.ink, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = (index + 1).toString(), style = TiopTheme.type.pill, color = palette.surface)
                }
                Text(text = step, style = TiopTheme.type.row, color = palette.ink, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Preview
@Composable
private fun TiopStepListPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopStepList(
                steps = listOf("Fais cuire les spaghettis dans l'eau salée.", "Fais revenir l'oignon et la tomate."),
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
