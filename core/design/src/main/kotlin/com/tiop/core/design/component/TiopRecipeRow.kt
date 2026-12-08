package com.tiop.core.design.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val RowHeight = 72.dp
private val ThumbnailSize = 52.dp
private val ThumbnailRadius = 12.dp
private val CookButtonSize = 40.dp

/**
 * A dish in the full list of the catalogue, inside a [TiopCard], as [recipe] describes it: a 72 dp row with its photo,
 * its name, the line under it and a round button that starts the cooking. Touching the row opens the dish with
 * [onOpen]. A divider follows the row unless it is the [last] one.
 */
@Composable
fun TiopRecipeRow(
    recipe: RecipeDisplay,
    onOpen: () -> Unit,
    onCook: () -> Unit,
    modifier: Modifier = Modifier,
    last: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = RowHeight)
            .clickable(role = Role.Button, onClick = onOpen)
            .padding(horizontal = CardPadding),
        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TiopRecipeMedia(
            photoUrl = recipe.photoUrl,
            shape = RoundedCornerShape(ThumbnailRadius),
            modifier = Modifier.size(ThumbnailSize),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = recipe.title,
                style = TiopTheme.type.rowStrong,
                color = TiopTheme.palette.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(text = recipe.meta, style = TiopTheme.type.subtitle, color = TiopTheme.inkMuted, maxLines = 1)
        }
        CookButton(size = CookButtonSize, contentDescription = recipe.cookDescription, onClick = onCook, border = true)
    }
    if (!last) CardDivider()
}

@Preview
@Composable
private fun TiopRecipeRowPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopCard(modifier = Modifier.padding(TiopSpacing.space4)) {
                TiopRecipeRow(
                    recipe = RecipeDisplay(
                        title = "Ndolé",
                        photoUrl = null,
                        meta = "90 min · Se garde 2 jours",
                        cookDescription = "Cuisiner Ndolé",
                    ),
                    onOpen = {},
                    onCook = {},
                )
                TiopRecipeRow(
                    recipe = RecipeDisplay(
                        title = "Eru",
                        photoUrl = null,
                        meta = "75 min · Wikibooks",
                        cookDescription = "Cuisiner Eru",
                    ),
                    onOpen = {},
                    onCook = {},
                    last = true,
                )
            }
        }
    }
}
