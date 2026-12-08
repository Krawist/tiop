package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.LocalAccent
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

private val SuggestionPadding = 20.dp

/**
 * The card of the day: the [content] (label, dish, meta, an optional [detail] such as a [TiopPlaceBox], and why),
 * then the [primary] action above its [secondary] alternative. Radius 24. Classic: the soft colour of the mood of the
 * day. Glass: a glass surface, the mood colouring the label only.
 */
@Composable
fun TiopSuggestionCard(
    content: SuggestionCardContent,
    primary: Pair<String, () -> Unit>,
    secondary: Pair<String, () -> Unit>,
    modifier: Modifier = Modifier,
    detail: (@Composable () -> Unit)? = null,
) {
    val accent = LocalAccent.current
    val shape = RoundedCornerShape(TiopRadius.large)
    val inside = @Composable {
        Column(
            modifier = Modifier.fillMaxWidth().padding(SuggestionPadding),
            verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
        ) {
            Text(text = content.label, style = TiopTheme.type.label, color = accent.ink)
            Text(
                text = content.title,
                style = TiopTheme.type.title,
                color = TiopTheme.palette.ink,
                modifier = Modifier.semantics { heading() },
            )
            Text(text = content.meta, style = TiopTheme.type.bodySmall, color = TiopTheme.inkMuted)
            detail?.invoke()
            content.sentence?.let { Text(text = it, style = TiopTheme.type.bodySmall, color = TiopTheme.palette.ink) }
            Column(
                modifier = Modifier.padding(top = TiopSpacing.space1),
                verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
            ) {
                TiopPrimaryButton(text = primary.first, onClick = primary.second)
                TiopSecondaryButton(text = secondary.first, onClick = secondary.second)
            }
        }
    }
    if (TiopTheme.style == TiopStyle.Glass) {
        GlassSurface(shape = shape, modifier = modifier.fillMaxWidth()) { inside() }
    } else {
        Column(modifier = modifier.fillMaxWidth().background(accent.soft, shape)) { inside() }
    }
}

@Preview
@Composable
private fun TiopSuggestionCardPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopSuggestionCard(
                content = SuggestionCardContent(
                    label = "Suggestion du jour",
                    title = "Spaghettis sautés au thon",
                    meta = "20 min · À cuisiner · 1 portion",
                    sentence = "Riche en protéines. Ajoute une poignée d'épinards : ça fait trois jours sans vert.",
                ),
                primary = "Ok, je cuisine" to {},
                secondary = "Autre chose" to {},
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
