package com.tiop.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.PlaceholderScreen
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

/**
 * « Bienvenue »: Tiop introduces itself and « C'est parti » calls [onStart]. A placeholder until the onboarding ticket
 * asks for the first name, the meals per day and the household.
 */
@Composable
internal fun WelcomeScreen(onStart: () -> Unit, modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = stringResource(R.string.onboarding_title),
        subtitle = stringResource(R.string.onboarding_text),
        modifier = modifier,
        action = { TiopPrimaryButton(text = stringResource(R.string.onboarding_start), onClick = onStart) },
    )
}

@Preview
@Composable
private fun WelcomeScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) { WelcomeScreen(onStart = {}) }
    }
}
