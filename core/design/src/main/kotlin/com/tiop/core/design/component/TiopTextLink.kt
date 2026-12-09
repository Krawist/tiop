package com.tiop.core.design.component

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

/**
 * A tertiary action in a flow, such as « Voir la source » or « Autre chose… »: 14 sp green text, underlined when
 * it stands [alone] on its line, with a touch area of 44 dp high. Its touch shows as a pill around the text, which
 * stays aligned with the text above and below it.
 */
@Composable
fun TiopTextLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, alone: Boolean = true) {
    Text(
        text = text,
        style = TiopTheme.type.label.copy(
            fontSize = TiopTheme.type.bodySmall.fontSize,
            textDecoration = if (alone) TextDecoration.Underline else null,
        ),
        color = TiopTheme.palette.greenStrong,
        modifier = modifier
            // The pill goes a little past the text on both sides; moving it back keeps the text in line.
            .offset(x = -TiopSpacing.space2)
            .heightIn(min = TiopSpacing.touchTarget)
            .clip(CircleShape)
            .tiopClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = TiopSpacing.space2)
            .wrapContentHeight(),
    )
}

@Preview
@Composable
private fun TiopTextLinkPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopTextLink(text = "Voir la source", onClick = {}, modifier = Modifier.padding(TiopSpacing.space4))
        }
    }
}
