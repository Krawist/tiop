package com.tiop.core.design.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassSurface

/** Space between the edges of a [TiopCard] and the text of its rows. */
internal val CardPadding = TiopSpacing.space4

private val CardElevation = 1.dp

/**
 * Container of a list of rows, such as [TiopListRow]s: white with a quiet border and a light shadow in the Classic
 * style, translucent in the Glass style. It does not blur, so that a scrolling screen of cards stays smooth. Its rows
 * reach its edges, so that a touched row lights up across the whole card, and they keep their text [CardPadding] away.
 */
@Composable
fun TiopCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(TiopRadius.medium)
    // The Classic card stands out from the white screen by its border and a shadow of one dp.
    val elevation = if (TiopTheme.style == TiopStyle.Classic) CardElevation else 0.dp
    GlassSurface(shape = shape, modifier = modifier.fillMaxWidth(), blur = false, elevation = elevation) {
        Column(modifier = Modifier.fillMaxWidth().clip(shape), content = content)
    }
}
