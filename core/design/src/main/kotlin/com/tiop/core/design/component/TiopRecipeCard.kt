package com.tiop.core.design.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val ThumbnailHeight = 120.dp
private val CookButtonSize = 36.dp
private val ThumbnailInset = 8.dp

/**
 * A dish in a grid of two columns, as [recipe] describes it: its photo with a round button that starts the cooking,
 * its name on two lines and the line under it. Touching the card opens the dish with [onOpen].
 *
 * @param tag An optional label at the top left of the photo, such as « Tout est là ».
 */
@Composable
fun TiopRecipeCard(
    recipe: RecipeDisplay,
    onOpen: () -> Unit,
    onCook: () -> Unit,
    modifier: Modifier = Modifier,
    tag: (@Composable () -> Unit)? = null,
) {
    val type = TiopTheme.type
    Column(
        modifier = modifier.clickable(role = Role.Button, onClick = onOpen),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(ThumbnailHeight)) {
            TiopRecipeMedia(
                photoUrl = recipe.photoUrl,
                shape = RoundedCornerShape(TiopRadius.medium),
                modifier = Modifier.fillMaxWidth().height(ThumbnailHeight),
            )
            tag?.let { Box(modifier = Modifier.align(Alignment.TopStart).padding(ThumbnailInset)) { it() } }
            CookButton(
                size = CookButtonSize,
                contentDescription = recipe.cookDescription,
                onClick = onCook,
                modifier = Modifier.align(Alignment.BottomEnd).padding(ThumbnailInset),
            )
        }
        // Two fixed lines, so the cards of a row stay aligned whatever the length of their titles.
        Text(
            text = recipe.title,
            style = type.bodySmall.copy(fontWeight = type.label.fontWeight),
            color = TiopTheme.palette.ink,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(text = recipe.meta, style = type.caption, color = TiopTheme.inkMuted, maxLines = 1)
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
                    recipe = RecipeDisplay(
                        title = "Spaghettis sautés au thon",
                        photoUrl = null,
                        meta = "20 min · TheMealDB",
                        cookDescription = "Cuisiner",
                    ),
                    onOpen = {},
                    onCook = {},
                    modifier = Modifier.weight(1f),
                )
                TiopRecipeCard(
                    recipe = RecipeDisplay(
                        title = "Purée et sardines",
                        photoUrl = null,
                        meta = "25 min · 5 sur 5",
                        cookDescription = "Cuisiner",
                    ),
                    onOpen = {},
                    onCook = {},
                    modifier = Modifier.weight(1f),
                    tag = { TiopTag(text = "Tout est là", tone = TagTone.Green) },
                )
            }
        }
    }
}
