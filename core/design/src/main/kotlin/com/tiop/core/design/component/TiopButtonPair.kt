package com.tiop.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

/**
 * Two buttons side by side of equal width, 8 dp apart: the [primary] action and its [secondary] alternative. The
 * primary goes left in a card (« Je cuisine ») and right in a flow (« Suivant »), as [primaryFirst] says.
 */
@Composable
fun TiopButtonPair(
    primary: String,
    onPrimary: () -> Unit,
    secondary: String,
    onSecondary: () -> Unit,
    modifier: Modifier = Modifier,
    primaryFirst: Boolean = true,
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        if (primaryFirst) TiopPrimaryButton(text = primary, onClick = onPrimary, modifier = Modifier.weight(1f))
        TiopSecondaryButton(text = secondary, onClick = onSecondary, modifier = Modifier.weight(1f))
        if (!primaryFirst) TiopPrimaryButton(text = primary, onClick = onPrimary, modifier = Modifier.weight(1f))
    }
}

@Preview
@Composable
private fun TiopButtonPairPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopButtonPair(
                primary = "Je cuisine",
                onPrimary = {},
                secondary = "Surprends-moi",
                onSecondary = {},
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
