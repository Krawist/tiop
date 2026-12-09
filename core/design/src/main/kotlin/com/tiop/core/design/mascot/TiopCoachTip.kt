package com.tiop.core.design.mascot

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Mood

private val TipMascotSize = 64.dp
private val TipButtonHeight = 40.dp

// The screen darkens behind the tip, so that only Tiop and what it shows stand out.
private const val SCRIM_ALPHA = 0.45f
private const val LATER_ALPHA = 0.9f

/**
 * A tip of Tiop shown once on a screen, over a dark veil: the mascot waving, what it says in its bubble, then the
 * button [action] (such as « Essayer ») which [onAction] follows, and [later] which [onDismiss] follows, as a
 * touch on the veil does. It sits [bottom] above the bottom of the screen, near what it shows.
 */
@Composable
fun TiopCoachTip(
    text: String,
    action: String,
    onAction: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    later: String? = null,
    bottom: Dp = TiopSpacing.space6,
) {
    val palette = TiopTheme.palette
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.ink.copy(alpha = SCRIM_ALPHA))
            .clickable(
                interactionSource = remember {
                    MutableInteractionSource()
                },
                indication = null,
                onClick = onDismiss,
            ),
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .safeDrawingPadding()
                .padding(start = TiopSpacing.space5, end = TiopSpacing.space5, bottom = bottom),
            horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2 + 2.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            TiopMascot(
                mood = Mood.Balanced,
                size = TipMascotSize,
                contentDescription = null,
                reaction = MascotReaction.Wave,
            )
            Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2 + 2.dp)) {
                TiopSpeechBubble(text = text)
                Row(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
                    TipButton(
                        text = action,
                        fill = palette.greenStrong,
                        ink = palette.onGreenStrong,
                        onClick = onAction,
                    )
                    later?.let {
                        TipButton(
                            text = it,
                            fill = Color.White.copy(alpha = LATER_ALPHA),
                            ink = palette.ink,
                            onClick = onDismiss,
                        )
                    }
                }
            }
        }
    }
}

/** Draws one button of the tip: a pill of [fill] with its [text] in [ink]. */
@Composable
private fun TipButton(text: String, fill: Color, ink: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(TipButtonHeight)
            .clip(CircleShape)
            .background(fill)
            .tiopClickable(onClick = onClick)
            .padding(horizontal = TiopSpacing.space4),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = TiopTheme.type.label, color = ink)
    }
}

@Preview(heightDp = 600)
@Composable
private fun TiopCoachTipPreview() {
    TiopTheme {
        TiopCoachTip(
            text = "Psst ! Pas tout sous la main ? Je peux réécrire cette recette avec ce que tu as.",
            action = "Essayer",
            later = "Plus tard",
            onAction = {},
            onDismiss = {},
        )
    }
}
