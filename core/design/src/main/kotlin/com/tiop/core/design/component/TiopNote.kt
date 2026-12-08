package com.tiop.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val NoteIconSize = 20.dp

/**
 * A quiet note under a card, such as what « J'y vais » sends to Cauri: an icon of money spent and the [text], muted.
 * Radius 16, padding 16.
 */
@Composable
fun TiopNote(text: String, modifier: Modifier = Modifier) {
    TiopCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(TiopSpacing.space4),
            horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_wallet),
                contentDescription = null,
                tint = TiopTheme.inkMuted,
                modifier = Modifier.size(NoteIconSize),
            )
            Text(text = text, style = TiopTheme.type.bodySmall, color = TiopTheme.inkMuted)
        }
    }
}

@Preview
@Composable
private fun TiopNotePreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopNote(
                text = "Si tu dis « J'y vais », la dépense estimée arrive dans Cauri.",
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
