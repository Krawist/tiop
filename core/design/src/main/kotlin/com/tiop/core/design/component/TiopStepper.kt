package com.tiop.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

private val ButtonSize = 36.dp
private const val DISABLED_ALPHA = 0.4f

/**
 * A number the user moves one by one, such as the portions of a recipe: round 36 dp « − » and « + » buttons around
 * the [label] of the value, such as « Pour 2 ».
 *
 * @param onDecrease What « − » does; `null` at the lowest value, which dims the button.
 * @param onIncrease What « + » does; `null` at the highest value, which dims the button.
 * @param descriptions What « − » and « + » do, read by TalkBack, such as « Une portion de moins ».
 */
@Composable
fun TiopStepper(
    label: String,
    onDecrease: (() -> Unit)?,
    onIncrease: (() -> Unit)?,
    descriptions: Pair<String, String>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepButton(symbol = "−", description = descriptions.first, onClick = onDecrease)
        Text(text = label, style = TiopTheme.type.label.copy(fontSize = TiopTheme.type.bodySmall.fontSize))
        StepButton(symbol = "+", description = descriptions.second, onClick = onIncrease)
    }
}

/** Draws one round button of the stepper with its [symbol], dimmed and inert without [onClick]. */
@Composable
private fun StepButton(symbol: String, description: String, onClick: (() -> Unit)?) {
    val enabled = onClick != null
    GlassSurface(
        shape = CircleShape,
        modifier = Modifier.size(ButtonSize).alpha(if (enabled) 1f else DISABLED_ALPHA),
        blur = false,
        interaction = Modifier
            .tiopClickable(enabled = enabled, role = Role.Button, onClick = { onClick?.invoke() })
            .semantics { contentDescription = description },
    ) {
        Box(modifier = Modifier.size(ButtonSize), contentAlignment = Alignment.Center) {
            Text(text = symbol, style = TiopTheme.type.topBarTitle, color = TiopTheme.palette.ink)
        }
    }
}

@Preview
@Composable
private fun TiopStepperPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopStepper(
                label = "Pour 1",
                onDecrease = null,
                onIncrease = {},
                descriptions = "Une portion de moins" to "Une portion de plus",
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
