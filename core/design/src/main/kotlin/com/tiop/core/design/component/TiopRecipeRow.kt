package com.tiop.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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

private val RowRadius = 20.dp
private val RowPadding = 10.dp
private val PhotoSize = 88.dp
private val PhotoRadius = 14.dp
private val BadgeGap = 6.dp
private val RowElevation = 1.dp

/**
 * A dish in a list, as [recipe] describes it, in the « ligne riche » style: a card with its square photo, its name,
 * the line under it and its [badges], such as what the user has and what it brings. Touching the card opens the dish
 * with [onOpen]: cooking starts only from the recipe page.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TiopRecipeRow(
    recipe: RecipeDisplay,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    badges: @Composable FlowRowScope.() -> Unit = {},
) {
    val shape = RoundedCornerShape(RowRadius)
    val elevation = if (TiopTheme.style == TiopStyle.Classic) RowElevation else 0.dp
    val press = rememberPress()
    GlassSurface(
        shape = shape,
        modifier = modifier.pressScale(press).fillMaxWidth(),
        blur = false,
        elevation = elevation,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().tiopClickable(
                role = Role.Button,
                source = press,
                onClick = onOpen,
            ).padding(RowPadding),
            horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TiopRecipeMedia(
                photoUrl = recipe.photoUrl,
                shape = RoundedCornerShape(PhotoRadius),
                modifier = Modifier.size(PhotoSize),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(TiopSpacing.space1)) {
                Text(
                    text = recipe.title,
                    style = TiopTheme.type.body.copy(fontWeight = FontWeight.SemiBold),
                    color = TiopTheme.palette.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = recipe.meta,
                    style = TiopTheme.type.subtitle,
                    color = TiopTheme.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(BadgeGap),
                    verticalArrangement = Arrangement.spacedBy(BadgeGap),
                    content = badges,
                )
            }
        }
    }
}

@Preview
@Composable
private fun TiopRecipeRowPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            Column(
                modifier = Modifier.padding(TiopSpacing.space4),
                verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
            ) {
                TiopRecipeRow(
                    recipe = RecipeDisplay(
                        title = "Spaghettis sautés au thon",
                        photoUrl = null,
                        meta = "20 min · Claudy",
                    ),
                    onOpen = {},
                ) {
                    TiopTag(text = "Tu as tout", tone = TagTone.Green)
                    TiopTag(text = "Bon en protéines", tone = TagTone.Green, icon = R.drawable.ic_status_good)
                }
                TiopRecipeRow(
                    recipe = RecipeDisplay(title = "Ndolé", photoUrl = null, meta = "90 min · Se garde 2 jours"),
                    onOpen = {},
                ) {
                    TiopTag(text = "Il manque 2 ingrédients", tone = TagTone.Red)
                    TiopTag(text = "Beaucoup de gras", tone = TagTone.Red, icon = R.drawable.ic_status_excess)
                }
            }
        }
    }
}
