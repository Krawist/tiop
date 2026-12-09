package com.tiop.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

// The title starts a little inside the card's edge, as in the mockups.
private val TitleInset = 4.dp

/**
 * Draws a section of Réglages or of a page it opens: its [title] in Outfit 17 sp, which TalkBack reads as a heading,
 * above its [content], usually one [TiopCard] of [TiopSettingsRow]s.
 */
@Composable
fun TiopSettingsSection(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        Text(
            text = title,
            style = TiopTheme.type.sectionTitle,
            color = TiopTheme.palette.ink,
            modifier = Modifier.padding(start = TitleInset).semantics { heading() },
        )
        content()
    }
}

@Preview
@Composable
private fun TiopSettingsSectionPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopSettingsSection(title = "Toi", modifier = Modifier.padding(TiopSpacing.space4)) {
                TiopCard {
                    TiopSettingsRow(
                        label = "Repas par jour",
                        icon = R.drawable.ic_clock,
                        tileColor = TiopTheme.palette.amber,
                        value = "1",
                        last = true,
                        onClick = {},
                    )
                }
            }
        }
    }
}
