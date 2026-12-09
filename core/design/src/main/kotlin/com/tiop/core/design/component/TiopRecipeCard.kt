package com.tiop.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.pressScale
import com.tiop.core.design.interaction.rememberPress
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

/** The width of a card in a row that scrolls sideways. */
val RecipeCardWidth = 156.dp

private val CardRadius = 18.dp
private val PhotoHeight = 112.dp
private val BadgeInset = 8.dp
private val CardElevation = 1.dp

/**
 * A dish in a row that scrolls sideways, as [recipe] describes it: a card with its photo, a [badge] at the bottom left
 * of the photo such as « −1 » or « Tu as tout », its name on two lines and the line under it. Touching the card opens
 * the dish with [onOpen]: cooking starts only from the recipe page.
 */
@Composable
fun TiopRecipeCard(
    recipe: RecipeDisplay,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    badge: (@Composable () -> Unit)? = null,
) {
    val type = TiopTheme.type
    val elevation = if (TiopTheme.style == TiopStyle.Classic) CardElevation else 0.dp
    val press = rememberPress()
    GlassSurface(
        shape = RoundedCornerShape(CardRadius),
        modifier = modifier.pressScale(press),
        blur = false,
        elevation = elevation,
    ) {
        Column(modifier = Modifier.fillMaxWidth().tiopClickable(role = Role.Button, source = press, onClick = onOpen)) {
            Box(modifier = Modifier.fillMaxWidth().height(PhotoHeight)) {
                TiopRecipeMedia(
                    photoUrl = recipe.photoUrl,
                    shape = RectangleShape,
                    modifier = Modifier.fillMaxWidth().height(PhotoHeight),
                )
                badge?.let { Box(modifier = Modifier.align(Alignment.BottomStart).padding(BadgeInset)) { it() } }
            }
            Column(
                modifier = Modifier.padding(
                    start = TiopSpacing.space2 + TiopSpacing.space1 / 2,
                    end = TiopSpacing.space2 + TiopSpacing.space1 / 2,
                    top = TiopSpacing.space2,
                    bottom = TiopSpacing.space2 + TiopSpacing.space1 / 2,
                ),
                verticalArrangement = Arrangement.spacedBy(TiopSpacing.space1 / 2),
            ) {
                // Two fixed lines, so the cards of a row stay aligned whatever the length of their titles.
                Text(
                    text = recipe.title,
                    style = type.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TiopTheme.palette.ink,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(text = recipe.meta, style = type.caption, color = TiopTheme.inkMuted, maxLines = 1)
            }
        }
    }
}

@Preview
@Composable
private fun TiopRecipeCardPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            Row(
                modifier = Modifier.padding(TiopSpacing.space4),
                horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
            ) {
                TiopRecipeCard(
                    recipe = RecipeDisplay(title = "Spaghettis sautés au thon", photoUrl = null, meta = "20 min"),
                    onOpen = {},
                    modifier = Modifier.width(RecipeCardWidth),
                    badge = { TiopTag(text = "Tu as tout", tone = TagTone.Green) },
                )
                TiopRecipeCard(
                    recipe = RecipeDisplay(title = "Ndolé", photoUrl = null, meta = "90 min"),
                    onOpen = {},
                    modifier = Modifier.width(RecipeCardWidth),
                    badge = { TiopTag(text = "−2", tone = TagTone.Amber) },
                )
            }
        }
    }
}
