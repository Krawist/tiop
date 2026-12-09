package com.tiop.core.design.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.pressScale
import com.tiop.core.design.interaction.rememberPress
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

/**
 * The alternative to the main action, such as « Autre chose » or « Ouvrir Health Connect », with the measurements of
 * [TiopPrimaryButton]: white with a quiet border in the Classic style, a glass surface in the Glass style.
 *
 * @param height [PrimaryButtonHeight] inside a screen, [PrimaryButtonBottomHeight] at its bottom.
 */
@Composable
fun TiopSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = PrimaryButtonHeight,
) {
    val press = rememberPress()
    GlassSurface(
        shape = RoundedCornerShape(TiopRadius.medium),
        modifier = modifier.pressScale(press).fillMaxWidth(),
        blur = false,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .tiopClickable(role = Role.Button, source = press, onClick = onClick)
                .padding(horizontal = TiopSpacing.space4),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = text, style = TiopTheme.type.buttonSecondary, color = TiopTheme.palette.ink)
        }
    }
}

@Preview
@Composable
private fun TiopSecondaryButtonPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopSecondaryButton(text = "Autre chose", onClick = {}, modifier = Modifier.padding(TiopSpacing.space4))
        }
    }
}
