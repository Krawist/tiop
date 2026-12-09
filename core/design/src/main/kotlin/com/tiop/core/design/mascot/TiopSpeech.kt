package com.tiop.core.design.mascot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

private val SpeechMascotSize = 44.dp
private val BubbleCorner = 18.dp
private val BubbleTail = 4.dp
private val BubbleGap = 10.dp
private val BubbleElevation = 1.dp

// The bubble starts from the mascot: its corner on the mascot's side is the tail.
private val BubbleShape = RoundedCornerShape(
    topStart = BubbleTail,
    topEnd = BubbleCorner,
    bottomEnd = BubbleCorner,
    bottomStart = BubbleCorner,
)

/** Tiop saying [text], in a bubble next to the mascot in [mood]. Tiop speaks to the user simply, as « tu ». */
@Composable
fun TiopSpeech(text: String, mood: Mood, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(BubbleGap),
        verticalAlignment = Alignment.Top,
    ) {
        TiopMascot(mood = mood, size = SpeechMascotSize, contentDescription = null)
        TiopSpeechBubble(text = text)
    }
}

/**
 * What Tiop says, in its bubble: white with a quiet border in the Classic style, glass in the Glass style, its top
 * left corner pointed towards the mascot.
 */
@Composable
fun TiopSpeechBubble(text: String, modifier: Modifier = Modifier) {
    val elevation = if (TiopTheme.style == TiopStyle.Classic) BubbleElevation else 0.dp
    GlassSurface(shape = BubbleShape, modifier = modifier, blur = false, elevation = elevation) {
        Text(
            text = text,
            style = TiopTheme.type.row,
            color = TiopTheme.palette.ink,
            modifier = Modifier.padding(horizontal = TiopSpacing.space3 + 2.dp, vertical = TiopSpacing.space3),
        )
    }
}

@Preview
@Composable
private fun TiopSpeechPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopSpeech(
                text = "Il te reste du riz d'hier. Je te propose un riz sauté aux œufs.",
                mood = Mood.Suggestion,
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
