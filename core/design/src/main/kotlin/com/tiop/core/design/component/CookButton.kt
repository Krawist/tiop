package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassSurface

private val PlayIconSize = 16.dp

/**
 * Draws a round button of [size] with a play triangle in green, which starts the cooking with [onClick]; a quiet
 * [border] around it in the Classic style when it sits on a card rather than on a photo.
 */
@Composable
internal fun CookButton(
    size: Dp,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    border: Boolean = false,
) {
    val palette = TiopTheme.palette
    val content = @Composable {
        Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.ic_play),
                contentDescription = contentDescription,
                tint = palette.greenStrong,
                modifier = Modifier.size(PlayIconSize),
            )
        }
    }
    val click = Modifier.tiopClickable(role = Role.Button, onClick = onClick)
    if (border || TiopTheme.style == TiopStyle.Glass) {
        GlassSurface(shape = CircleShape, modifier = modifier.size(size), interaction = click) { content() }
    } else {
        Box(modifier = modifier.size(size).clip(CircleShape).background(palette.surfaceRaised).then(click)) {
            content()
        }
    }
}
