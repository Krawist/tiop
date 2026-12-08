package com.tiop.feature.today

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.tiop.core.design.R as DesignR
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.PlaceholderScreen
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopIconButton
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

/**
 * « Aujourd'hui », with the Réglages button at the top right that calls [onOpenSettings]. A placeholder until the
 * suggestion of the day.
 */
@Composable
internal fun TodayScreen(onOpenSettings: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        PlaceholderScreen(
            title = stringResource(R.string.today_title),
            subtitle = stringResource(R.string.today_text),
        )
        TiopIconButton(
            icon = DesignR.drawable.ic_settings,
            contentDescription = stringResource(R.string.today_settings),
            onClick = onOpenSettings,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .safeDrawingPadding()
                .padding(TiopSpacing.space4),
        )
    }
}

@Preview
@Composable
private fun TodayScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) { TodayScreen(onOpenSettings = {}) }
    }
}
