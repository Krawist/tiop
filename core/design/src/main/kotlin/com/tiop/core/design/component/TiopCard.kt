package com.tiop.core.design.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import io.github.krawist.design.glass.GlassSurface

/**
 * Container of a list of [TiopListRow]s: opaque white with a quiet border in the Classic style, translucent in the
 * Glass style. It does not blur, so that a scrolling screen of cards stays smooth.
 */
@Composable
fun TiopCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    GlassSurface(shape = RoundedCornerShape(TiopRadius.medium), modifier = modifier.fillMaxWidth(), blur = false) {
        Column(modifier = Modifier.padding(horizontal = TiopSpacing.space4), content = content)
    }
}
