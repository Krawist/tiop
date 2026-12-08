package com.tiop.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.tiop.core.design.theme.TiopSpacing

/** Draws a part of a page: its [title] as a small heading above its [content]. */
@Composable
fun TiopSection(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        TiopSectionLabel(text = title)
        content()
    }
}
