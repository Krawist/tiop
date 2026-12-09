package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.pressScale
import com.tiop.core.design.interaction.rememberPress
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

/** Height of a primary button inside a screen. */
val PrimaryButtonHeight = 52.dp

/** Height of a primary button at the bottom of a screen. */
val PrimaryButtonBottomHeight = 56.dp

// A disabled button is faded to 45 %.
private const val DISABLED_ALPHA = 0.45f

// The Glass button is green glass: the strong colour at 88 %, with a white border at 35 %.
private const val GLASS_FILL_ALPHA = 0.88f
private const val GLASS_BORDER_ALPHA = 0.35f
private val GlassBorderWidth = 1.dp

/**
 * The one main action of a screen, full width. Terracotta in the Classic style, green glass in the Glass style,
 * with white text.
 *
 * @param height [PrimaryButtonHeight] inside a screen, [PrimaryButtonBottomHeight] at its bottom.
 * @param enabled Whether it can be touched; a disabled button is faded.
 */
@Composable
fun TiopPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = PrimaryButtonHeight,
    enabled: Boolean = true,
) {
    val palette = TiopTheme.palette
    val press = rememberPress()
    val shape = RoundedCornerShape(TiopRadius.medium)
    val fill = if (TiopTheme.style == TiopStyle.Glass) {
        Modifier
            .background(palette.greenStrong.copy(alpha = GLASS_FILL_ALPHA), shape)
            .border(GlassBorderWidth, Color.White.copy(alpha = GLASS_BORDER_ALPHA), shape)
    } else {
        Modifier.background(palette.greenStrong, shape)
    }
    Box(
        modifier = modifier
            .pressScale(press)
            .fillMaxWidth()
            .height(height)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .clip(shape)
            .then(fill)
            .tiopClickable(enabled = enabled, role = Role.Button, source = press, onClick = onClick)
            .padding(horizontal = TiopSpacing.space4),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = TiopTheme.type.button, color = palette.onGreenStrong)
    }
}

@Preview
@Composable
private fun TiopPrimaryButtonPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopPrimaryButton(text = "C'est parti", onClick = {}, modifier = Modifier.padding(TiopSpacing.space4))
        }
    }
}
