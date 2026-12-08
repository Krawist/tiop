package com.tiop.core.design.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.tiop.core.design.theme.TiopTheme

/** Draws the small title of a part of a page, such as « Ingrédients », which TalkBack reads as a heading. */
@Composable
fun TiopSectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = TiopTheme.type.label,
        color = TiopTheme.inkMuted,
        modifier = modifier.semantics { heading() },
    )
}
