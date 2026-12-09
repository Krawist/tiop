package com.tiop.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

/**
 * The title of a section of a scrolling page, such as « Ta semaine », in Outfit, with an optional link on the right,
 * such as « Voir le bilan », which calls [onAction].
 */
@Composable
fun TiopSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: () -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = TiopTheme.type.headline,
            color = TiopTheme.palette.ink,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        action?.let { TiopTextLink(text = it, onClick = onAction, alone = false) }
    }
}

@Preview
@Composable
private fun TiopSectionHeaderPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopSectionHeader(
                title = "Ta semaine",
                action = "Voir le bilan",
                onAction = {},
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
