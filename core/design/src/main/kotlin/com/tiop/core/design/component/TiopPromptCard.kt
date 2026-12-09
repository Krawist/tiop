package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.mascot.TiopMascot
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val PromptRadius = 20.dp
private val PromptMascotSize = 44.dp
private val ActionRadius = 12.dp
private val ActionPadding = 14.dp
private val LineGap = 1.dp

// On the Glass backdrop, the soft green becomes a tint of the green.
private const val GLASS_GREEN_ALPHA = 0.16f

/**
 * A question Tiop asks, such as « Tu as déjà mangé ? »: the mascot in the balanced mood, the [title] and its [text] in
 * green on the soft green, then a small green button [action]. Touching the button calls [onAction].
 */
@Composable
fun TiopPromptCard(title: String, text: String, action: String, onAction: () -> Unit, modifier: Modifier = Modifier) {
    val palette = TiopTheme.palette
    val background = if (TiopTheme.style == TiopStyle.Glass) {
        palette.green.copy(alpha = GLASS_GREEN_ALPHA)
    } else {
        palette.greenSoft
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(background, RoundedCornerShape(PromptRadius))
            .padding(start = ActionPadding, end = TiopSpacing.space3)
            .padding(vertical = TiopSpacing.space3),
        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TiopMascot(mood = Mood.Balanced, size = PromptMascotSize, contentDescription = null)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LineGap)) {
            Text(
                text = title,
                style = TiopTheme.type.row.copy(fontWeight = FontWeight.SemiBold),
                color = palette.greenInk,
            )
            Text(text = text, style = TiopTheme.type.subtitle, color = palette.greenInk)
        }
        val shape = RoundedCornerShape(ActionRadius)
        Box(
            modifier = Modifier
                .height(TiopSpacing.touchTarget)
                .clip(shape)
                .background(palette.greenStrong, shape)
                .tiopClickable(role = Role.Button, onClick = onAction)
                .padding(horizontal = ActionPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = action,
                style = TiopTheme.type.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.onGreenStrong,
                maxLines = 1,
            )
        }
    }
}

@Preview
@Composable
private fun TiopPromptCardPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopPromptCard(
                title = "Tu as déjà mangé ?",
                text = "Note-le en un geste, Tiop s'occupe du reste.",
                action = "J'ai mangé",
                onAction = {},
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
