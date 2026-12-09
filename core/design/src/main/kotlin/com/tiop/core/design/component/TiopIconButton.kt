package com.tiop.core.design.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.pressScale
import com.tiop.core.design.interaction.rememberPress
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

private val IconSize = 22.dp

/**
 * An action without text, such as back or Réglages: a 44 dp circle, white with a quiet border in the Classic style,
 * a round pill of glass in the Glass style.
 *
 * @param contentDescription What the button does, read by TalkBack.
 */
@Composable
fun TiopIconButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val press = rememberPress()
    GlassSurface(
        shape = CircleShape,
        modifier = modifier.pressScale(press).size(TiopSpacing.touchTarget),
        interaction = Modifier.tiopClickable(role = Role.Button, source = press, onClick = onClick),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(icon),
                contentDescription = contentDescription,
                tint = TiopTheme.palette.ink,
                modifier = Modifier.size(IconSize),
            )
        }
    }
}

@Preview
@Composable
private fun TiopIconButtonPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopIconButton(
                icon = R.drawable.ic_settings,
                contentDescription = "Réglages",
                onClick = {},
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
