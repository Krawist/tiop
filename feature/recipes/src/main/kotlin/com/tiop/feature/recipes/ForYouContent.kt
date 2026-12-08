package com.tiop.feature.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.tiop.core.design.component.TagTone
import com.tiop.core.design.component.TiopButtonPair
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopRecipeCard
import com.tiop.core.design.component.TiopRecipeMedia
import com.tiop.core.design.component.TiopTag
import com.tiop.core.design.mascot.TiopMascot
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Mood

private val PickMediaHeight = 168.dp
private val PickMascotSize = 44.dp
private const val GRID_COLUMNS = 2

/** Adds « Pour toi » to the list: the dish picked on a whim, then the quick dishes in a grid of two columns. */
internal fun LazyListScope.forYouContent(
    state: RecipesUiState,
    actions: RecipesActions,
    onOpenRecipe: (String) -> Unit,
    onCook: (String) -> Unit,
) {
    state.pick?.let { pick ->
        item(key = "pick") {
            PickCard(item = pick, onCook = { onCook(pick.id) }, onSurprise = actions::onSurprise)
        }
    }
    if (state.quick.isNotEmpty()) {
        item(key = "quick-title") {
            SectionTitle(
                title = stringResource(R.string.recipes_quick_title),
                subtitle = stringResource(R.string.recipes_quick_subtitle),
            )
        }
        state.quick.chunked(GRID_COLUMNS).forEach { pair ->
            item(key = "quick-${pair.first().id}") {
                Row(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
                    pair.forEach { item ->
                        TiopRecipeCard(
                            title = item.name,
                            meta = recipeMeta(item),
                            cookDescription = stringResource(R.string.recipes_cook_dish, item.name),
                            onOpen = { onOpenRecipe(item.id) },
                            onCook = { onCook(item.id) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    // A lone card keeps half the width, as in a full row.
                    if (pair.size < GRID_COLUMNS) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/** Draws the dish picked on a whim, with « Je cuisine » and « Surprends-moi ». */
@Composable
private fun PickCard(item: RecipeItem, onCook: () -> Unit, onSurprise: () -> Unit) {
    TiopCard {
        Box(modifier = Modifier.fillMaxWidth().height(PickMediaHeight)) {
            // The card clips its content to its own corners: the photo needs no shape of its own.
            TiopRecipeMedia(shape = RectangleShape, modifier = Modifier.fillMaxWidth().height(PickMediaHeight))
            TiopTag(
                text = stringResource(R.string.recipes_pick_tag),
                tone = TagTone.Plantain,
                modifier = Modifier.align(Alignment.BottomStart).padding(TiopSpacing.space3),
            )
            TiopMascot(
                mood = Mood.Suggestion,
                size = PickMascotSize,
                modifier = Modifier.align(Alignment.TopEnd).padding(TiopSpacing.space3),
            )
        }
        Column(
            modifier = Modifier.padding(TiopSpacing.space4),
            verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
        ) {
            Column {
                Text(text = item.name, style = TiopTheme.type.headline, color = TiopTheme.palette.ink)
                Text(text = recipeMeta(item), style = TiopTheme.type.subtitle, color = TiopTheme.inkMuted)
            }
            TiopButtonPair(
                primary = stringResource(R.string.recipes_cook),
                onPrimary = onCook,
                secondary = stringResource(R.string.recipes_surprise),
                onSecondary = onSurprise,
            )
        }
    }
}

/** Draws the [title] of a group of dishes and the [subtitle] that says what it is for. */
@Composable
internal fun SectionTitle(title: String, subtitle: String) {
    Column(modifier = Modifier.padding(top = TiopSpacing.space2)) {
        Text(
            text = title,
            style = TiopTheme.type.topBarTitle,
            color = TiopTheme.palette.ink,
            modifier = Modifier.semantics { heading() },
        )
        Text(text = subtitle, style = TiopTheme.type.subtitle, color = TiopTheme.inkMuted)
    }
}
