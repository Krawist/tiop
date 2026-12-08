package com.tiop.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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

private val PinSize = 22.dp

/**
 * The place where to buy the dish of the day, inside its card: a pin, the [name] of the place and the [detail] under
 * it, such as « Ouvert jusqu'à 22:00 · noté 4 fois ». Radius 16, padding 12 by 16.
 */
@Composable
fun TiopPlaceBox(name: String, detail: String, modifier: Modifier = Modifier) {
    TiopCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TiopSpacing.space4, vertical = TiopSpacing.space3),
            horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_tab_places),
                contentDescription = null,
                tint = TiopTheme.palette.terracottaStrong,
                modifier = Modifier.size(PinSize),
            )
            Column {
                Text(text = name, style = TiopTheme.type.rowStrong, color = TiopTheme.palette.ink)
                Text(text = detail, style = TiopTheme.type.subtitle, color = TiopTheme.inkMuted)
            }
        }
    }
}

@Preview
@Composable
private fun TiopPlaceBoxPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopPlaceBox(
                name = "Chez Mama Rose",
                detail = "Ouvert jusqu'à 22:00 · noté 4 fois",
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
