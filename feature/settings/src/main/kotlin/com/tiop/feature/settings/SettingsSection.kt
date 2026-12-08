package com.tiop.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme

/** A section of a settings screen: its [title] as a small heading above its [content]. */
@Composable
internal fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        Text(
            text = title,
            style = TiopTheme.type.label,
            color = TiopTheme.inkMuted,
            modifier = Modifier.semantics { heading() },
        )
        content()
    }
}
