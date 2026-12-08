package com.tiop.feature.places

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.PlaceholderScreen
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

/** « Carte », the tab of the places where the user eats. A placeholder until its ticket. */
@Composable
internal fun PlacesScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = stringResource(R.string.places_title),
        subtitle = stringResource(R.string.places_text),
        modifier = modifier,
    )
}

@Preview
@Composable
private fun PlacesScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) { PlacesScreen() }
    }
}
