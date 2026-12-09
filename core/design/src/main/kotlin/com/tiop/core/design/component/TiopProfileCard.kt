package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.mascot.TiopMascot
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val CardRadius = 22.dp
private val CardBorder = 1.dp
private val CardGap = 14.dp
private val BadgeSize = 64.dp
private val BadgeRadius = 20.dp
private val BadgeElevation = 2.dp
private val MascotSize = 54.dp
private val TextGap = 2.dp
private val ChevronSize = 20.dp

// The Classic border is a light green; on glass, the soft fill is green at 16 % so that the backdrop shows through.
private const val BORDER_ALPHA = 0.2f
private const val GLASS_FILL_ALPHA = 0.16f

/**
 * The card at the top of Réglages: the balanced mascot on a white badge, the user's [name] and a [summary] of the
 * household, such as « 1 repas par jour · 1 personne · cuisine camerounaise ». A touch calls [onClick].
 */
@Composable
fun TiopProfileCard(name: String, summary: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val palette = TiopTheme.palette
    val glass = TiopTheme.style == TiopStyle.Glass
    val shape = RoundedCornerShape(CardRadius)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (glass) palette.green.copy(alpha = GLASS_FILL_ALPHA) else palette.greenSoft, shape)
            .border(CardBorder, if (glass) palette.glassBorder else palette.green.copy(alpha = BORDER_ALPHA), shape)
            .tiopClickable(role = Role.Button, onClick = onClick)
            .padding(TiopSpacing.space4),
        horizontalArrangement = Arrangement.spacedBy(CardGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val badge = RoundedCornerShape(BadgeRadius)
        Box(
            modifier = Modifier
                .size(BadgeSize)
                .shadow(elevation = BadgeElevation, shape = badge, spotColor = palette.greenInk)
                .background(palette.surface, badge),
            contentAlignment = Alignment.Center,
        ) {
            TiopMascot(mood = Mood.Balanced, size = MascotSize, contentDescription = null)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(TextGap)) {
            Text(text = name, style = TiopTheme.type.profileName, color = palette.ink)
            Text(text = summary, style = TiopTheme.type.subtitle, color = palette.greenInk)
        }
        Icon(
            painter = painterResource(R.drawable.ic_chevron),
            contentDescription = null,
            tint = palette.greenInk,
            modifier = Modifier.size(ChevronSize),
        )
    }
}

@Preview
@Composable
private fun TiopProfileCardPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopProfileCard(
                name = "Krawist",
                summary = "1 repas par jour · 1 personne · cuisine camerounaise",
                onClick = {},
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
