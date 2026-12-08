package com.tiop.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.tiop.core.design.R
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

/**
 * Top of a screen opened from another: back on the left, then the title.
 *
 * @param backLabel Name of the back button, read by TalkBack.
 */
@Composable
fun TiopTopBar(title: String, backLabel: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().height(TiopSpacing.touchTarget),
        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TiopIconButton(icon = R.drawable.ic_back, contentDescription = backLabel, onClick = onBack)
        Text(
            text = title,
            style = TiopTheme.type.topBarTitle,
            color = TiopTheme.palette.ink,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Preview
@Composable
private fun TiopTopBarPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopTopBar(
                title = "Réglages",
                backLabel = "Retour",
                onBack = {},
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
