package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val SegmentHeight = 6.dp
private val SegmentGap = 6.dp

// On the Glass backdrop, the steps to come are white at 60 %, where the line colour would not show.
private const val GLASS_TODO_ALPHA = 0.6f

/**
 * How far the cooking is: one 6 dp segment per step out of [count], the [done] first ones in terracotta, the others
 * in the colour of the style.
 */
@Composable
fun TiopProgressSegments(count: Int, done: Int, modifier: Modifier = Modifier) {
    val palette = TiopTheme.palette
    val todo = if (TiopTheme.style ==
        TiopStyle.Glass
    ) {
        palette.surfaceRaised.copy(alpha = GLASS_TODO_ALPHA)
    } else {
        palette.line
    }
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(SegmentGap)) {
        repeat(count) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(SegmentHeight)
                    .background(if (index < done) palette.terracottaStrong else todo, CircleShape),
            )
        }
    }
}

@Preview
@Composable
private fun TiopProgressSegmentsPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopProgressSegments(count = 5, done = 3, modifier = Modifier.padding(TiopSpacing.space4))
        }
    }
}
