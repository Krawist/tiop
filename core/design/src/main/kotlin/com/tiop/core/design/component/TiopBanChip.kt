package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

/** Height of the chips of a list of foods, [TiopBanChip] and [TiopAddChip]. */
internal val FoodChipHeight = 34.dp

/** Space between the edges of a food chip and its text. */
internal val FoodChipPadding = 12.dp

/** Size of the icon before the text of a food chip. */
internal val FoodChipIconSize = 14.dp

private val IconGap = 6.dp

/** A food the user never wants in a dish, such as « Piment »: a red pill of 34 dp with a crossed circle. */
@Composable
fun TiopBanChip(text: String, modifier: Modifier = Modifier) {
    val palette = TiopTheme.palette
    Row(
        modifier = modifier
            .height(FoodChipHeight)
            .background(palette.redSoft, CircleShape)
            .padding(horizontal = FoodChipPadding),
        horizontalArrangement = Arrangement.spacedBy(IconGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_ban),
            contentDescription = null,
            tint = palette.redInk,
            modifier = Modifier.size(FoodChipIconSize),
        )
        Text(
            text = text,
            style = TiopTheme.type.label.copy(fontSize = TiopTheme.type.bodySmall.fontSize),
            color = palette.redInk,
        )
    }
}

@Preview
@Composable
private fun TiopBanChipPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            Row(
                modifier = Modifier.padding(TiopSpacing.space4),
                horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
            ) {
                TiopBanChip(text = "Piment")
                TiopBanChip(text = "Oignon cru")
                TiopAddChip(text = "Ajouter", onClick = {})
            }
        }
    }
}
