package com.tiop.core.design.mascot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val LineGap = 2.dp

/**
 * The top of Aujourd'hui: the [date], such as « Mardi 8 décembre », then « Bonjour {prénom} », or « Bonjour » alone
 * when the user gave no [firstName].
 */
@Composable
fun TiopGreeting(date: String, firstName: String?, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(LineGap)) {
        Text(text = date, style = TiopTheme.type.bodySmall, color = TiopTheme.inkMuted)
        Text(
            text = firstName?.takeIf { it.isNotBlank() }?.let { stringResource(R.string.greeting_named, it) }
                ?: stringResource(R.string.greeting),
            style = TiopTheme.type.greeting,
            color = TiopTheme.palette.ink,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Preview
@Composable
private fun TiopGreetingPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopGreeting(
                date = "Mardi 8 décembre",
                firstName = "Krawist",
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
