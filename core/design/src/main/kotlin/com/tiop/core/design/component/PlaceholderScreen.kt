package com.tiop.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.mascot.TiopMascot
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

/**
 * Temporary screen, used until a feature has its real screens: the mascot in the [mood], its [title] and a [subtitle]
 * in the centre, and an optional [action] under them. Transparent: the app draws the background behind it.
 */
@Composable
fun PlaceholderScreen(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    mood: Mood = Mood.Suggestion,
    action: @Composable () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = TiopSpacing.space4, vertical = TiopSpacing.space6),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TiopMascot(mood = mood, contentDescription = null)
        Text(
            text = title,
            style = TiopTheme.type.title,
            color = TiopTheme.palette.ink,
            modifier = Modifier.semantics { heading() },
        )
        Text(text = subtitle, style = TiopTheme.type.body, color = TiopTheme.inkMuted, textAlign = TextAlign.Center)
        action()
    }
}

@Preview
@Composable
private fun PlaceholderScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            PlaceholderScreen(title = "Recettes", subtitle = "Bientôt ici : les recettes faites pour toi.")
        }
    }
}
