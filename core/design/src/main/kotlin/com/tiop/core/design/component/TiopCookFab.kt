package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.pressScale
import com.tiop.core.design.interaction.rememberPress
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.mascot.MascotCanvas
import com.tiop.core.design.mascot.MascotColors
import com.tiop.core.design.mascot.MascotFace
import com.tiop.core.design.mascot.MascotPose
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val FabHeight = 56.dp
private val FabElevation = 8.dp
private val LabelStart = 70.dp
private val LabelEnd = 24.dp
private val MascotSize = 58.dp
private val MascotStart = 8.dp
private val MascotBottom = 6.dp

/**
 * The floating button that starts cooking a recipe: a green pill with its [text], such as « Allons-y », and Tiop
 * sitting on its left, white with a big smile, peeking above the pill. It floats at the bottom right of the recipe
 * page; [contentDescription] is what TalkBack says of it.
 */
@Composable
fun TiopCookFab(text: String, contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val palette = TiopTheme.palette
    val press = rememberPress()
    Box(
        modifier = modifier.pressScale(press).semantics(mergeDescendants = true) {
            this.contentDescription =
                contentDescription
        },
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .height(FabHeight)
                .shadow(elevation = FabElevation, shape = CircleShape, spotColor = palette.greenStrong)
                .clip(CircleShape)
                .background(palette.greenStrong)
                .tiopClickable(role = Role.Button, source = press, onClick = onClick)
                .padding(start = LabelStart, end = LabelEnd),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(text = text, style = TiopTheme.type.fab, color = palette.onGreenStrong)
        }
        // Drawn after the pill so that it sits over it, a little higher than the pill.
        MascotCanvas(
            size = MascotSize,
            contentDescription = null,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = MascotStart, bottom = MascotBottom),
        ) {
            MascotPose(
                colors = MascotColors(
                    body = Color.White,
                    lid = palette.ink,
                    mouth = palette.ink,
                    eyeWhite = Color.White,
                    pupil = palette.ink,
                    steam = palette.line,
                    eyeOutline = palette.ink,
                ),
                face = MascotFace.BigSmile,
            )
        }
    }
}

@Preview
@Composable
private fun TiopCookFabPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopCookFab(
                text = "Allons-y",
                contentDescription = "Cuisiner cette recette",
                onClick = {},
                modifier = Modifier.padding(TiopSpacing.space5),
            )
        }
    }
}
