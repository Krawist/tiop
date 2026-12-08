package com.tiop.feature.settings.health

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.feature.settings.R

/**
 * What Tiop does with Health Connect: what it sends, that it reads nothing, and how to stop. Health Connect shows it
 * from its permission screens.
 */
@Composable
fun HealthRationaleScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
    ) {
        TiopTopBar(
            title = stringResource(R.string.health_rationale_title),
            backLabel = stringResource(R.string.settings_back),
            onBack = onBack,
        )
        listOf(R.string.health_rationale_sent, R.string.health_rationale_read, R.string.health_rationale_stop).forEach {
            Text(text = stringResource(it), style = TiopTheme.type.body, color = TiopTheme.palette.ink)
        }
    }
}
