package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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

private val FabSize = 56.dp
private val FabElevation = 8.dp
private val IconSize = 26.dp

// The green of the Glass style lets the backdrop show a little, as the primary button does.
private const val GLASS_ALPHA = 0.88f

/**
 * The round « + » beside the bottom bar: green with a soft green shadow, a white plus. It opens the sheet of the
 * main things to add; [contentDescription] is what TalkBack says of it, such as « Ajouter ».
 */
@Composable
fun TiopAddFab(contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val palette = TiopTheme.palette
    val fill = if (TiopTheme.style ==
        TiopStyle.Glass
    ) {
        palette.greenStrong.copy(alpha = GLASS_ALPHA)
    } else {
        palette.greenStrong
    }
    val press = rememberPress()
    Box(
        modifier = modifier
            .pressScale(press)
            .size(FabSize)
            .shadow(elevation = FabElevation, shape = CircleShape, spotColor = palette.greenStrong)
            .clip(CircleShape)
            .background(fill)
            .tiopClickable(role = Role.Button, source = press, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_plus),
            contentDescription = contentDescription,
            tint = palette.onGreenStrong,
            modifier = Modifier.size(IconSize),
        )
    }
}

@Preview
@Composable
private fun TiopAddFabPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopAddFab(contentDescription = "Ajouter", onClick = {}, modifier = Modifier.padding(TiopSpacing.space5))
        }
    }
}
