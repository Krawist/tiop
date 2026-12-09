package com.tiop.feature.recipes

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.tiop.core.design.component.RecipeCardWidth
import com.tiop.core.design.component.RecipeDisplay
import com.tiop.core.design.component.TagTone
import com.tiop.core.design.component.TiopButtonPair
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopRecipeCard
import com.tiop.core.design.component.TiopRecipeMedia
import com.tiop.core.design.component.TiopTag
import com.tiop.core.design.component.TiopTextLink
import com.tiop.core.design.interaction.appear
import com.tiop.core.design.mascot.LoaderKind
import com.tiop.core.design.mascot.TiopLoader
import com.tiop.core.design.mascot.TiopMascot
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Mood

private val PickMediaHeight = 168.dp
private val PickMascotSize = 44.dp

// The photo fades behind the thinking mascot.
private const val THINKING_SCRIM = 0.8f

/**
 * Adds « Pour toi » to the list: the dish picked on a whim, the quick dishes, the recipes discovered, then « Avec ce
 * que tu as », whose link [onOpenPantry] opens « Ton frigo ».
 */
internal fun LazyListScope.forYouContent(
    state: RecipesUiState,
    actions: RecipesActions,
    onOpenRecipe: (String) -> Unit,
    onCook: (String) -> Unit,
    onOpenPantry: () -> Unit,
) {
    state.pick?.let { pick ->
        spacedItem(key = "pick") {
            PickCard(
                item = pick,
                thinking = state.thinking,
                onCook = { onCook(pick.id) },
                onSurprise = actions::onSurprise,
            )
        }
    }
    state.shelves.forEach { shelf -> shelfRow(shelf = shelf, actions = actions, onOpenRecipe = onOpenRecipe) }
    // An empty fridge makes nothing: Tiop invites the user to fill it.
    if (state.fridgeEmpty) {
        spacedItem(key = "pantry-title") {
            SectionTitle(
                title = stringResource(R.string.recipes_pantry_title),
                subtitle = stringResource(R.string.recipes_pantry_empty),
            )
        }
    }
    spacedItem(key = "pantry-open") {
        TiopTextLink(text = stringResource(R.string.recipes_pantry_open), onClick = onOpenPantry)
    }
}

/**
 * Adds a section of « Pour toi »: its title with « Tout voir », which shows its dishes in « Toutes les recettes », then
 * its cards in a row that scrolls sideways; [onOpenRecipe] opens the card touched.
 */
private fun LazyListScope.shelfRow(shelf: RecipeShelf, actions: RecipesActions, onOpenRecipe: (String) -> Unit) {
    val (title, subtitle) = shelfTexts(shelf.shelf)
    spacedItem(key = "shelf-${shelf.shelf}-title", gap = TiopSpacing.space3) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Box(modifier = Modifier.weight(1f)) {
                SectionTitle(title = stringResource(title), subtitle = stringResource(subtitle))
            }
            shelf.shelf.filter?.let { filter ->
                TiopTextLink(text = stringResource(R.string.recipes_see_all), alone = false, onClick = {
                    actions.onTabSelected(RecipesTab.All)
                    actions.onFilterSelected(filter)
                })
            }
        }
    }
    spacedItem(key = "shelf-${shelf.shelf}") {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
            itemsIndexed(shelf.items, key = { _, item -> item.id }) { index, item ->
                TiopRecipeCard(
                    recipe = RecipeDisplay(title = item.name, photoUrl = item.photoUrl, meta = cardMeta(item)),
                    onOpen = { onOpenRecipe(item.id) },
                    modifier = Modifier.appear(index).width(RecipeCardWidth),
                    badge = item.missing?.let { { FridgeShortBadge(item = item) } },
                )
            }
        }
    }
}

/** Returns the time of the dish [item] for its card, such as « 20 min », or nothing when unknown. */
@Composable
private fun cardMeta(item: RecipeItem): String =
    item.minutes?.let { stringResource(R.string.recipes_minutes, it) }.orEmpty()

/** Returns the title and the subtitle of the section [shelf]. */
private fun shelfTexts(shelf: Shelf): Pair<Int, Int> = when (shelf) {
    Shelf.Fridge -> R.string.recipes_pantry_title to R.string.recipes_pantry_subtitle
    Shelf.Quick -> R.string.recipes_quick_title to R.string.recipes_quick_subtitle
    Shelf.Everyday -> R.string.recipes_everyday_title to R.string.recipes_everyday_subtitle
    Shelf.Cameroonian -> R.string.recipes_cameroonian_title to R.string.recipes_cameroonian_subtitle
    Shelf.Desserts -> R.string.recipes_desserts_title to R.string.recipes_desserts_subtitle
    Shelf.News -> R.string.recipes_news_title to R.string.recipes_news_subtitle
}

/** The filter of « Toutes les recettes » that shows the dishes of this section; `null` for the recipes discovered. */
private val Shelf.filter: RecipeFilter?
    get() = when (this) {
        Shelf.Fridge -> RecipeFilter.Fridge
        Shelf.Quick -> RecipeFilter.Quick
        Shelf.Everyday -> RecipeFilter.Everyday
        Shelf.Cameroonian -> RecipeFilter.Cameroonian
        Shelf.Desserts -> RecipeFilter.Sweet
        Shelf.News -> null
    }

/**
 * Draws the dish picked on a whim, with « Je cuisine » and « Surprends-moi »; while Tiop is [thinking] of another, the
 * photo fades behind the mascot looking for an idea.
 */
@Composable
private fun PickCard(item: RecipeItem, thinking: Boolean, onCook: () -> Unit, onSurprise: () -> Unit) {
    TiopCard {
        Box(modifier = Modifier.fillMaxWidth().height(PickMediaHeight)) {
            // The card clips its content to its own corners: the photo needs no shape of its own.
            TiopRecipeMedia(
                photoUrl = item.photoUrl,
                shape = RectangleShape,
                modifier = Modifier.fillMaxWidth().height(PickMediaHeight),
            )
            TiopTag(
                text = stringResource(R.string.recipes_pick_tag),
                tone = TagTone.Amber,
                modifier = Modifier.align(Alignment.BottomStart).padding(TiopSpacing.space3),
            )
            TiopMascot(
                mood = Mood.Suggestion,
                size = PickMascotSize,
                modifier = Modifier.align(Alignment.TopEnd).padding(TiopSpacing.space3),
            )
            val shown by animateFloatAsState(targetValue = if (thinking) 1f else 0f, label = "thinking")
            if (shown > 0f) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(shown)
                        .background(TiopTheme.palette.surface.copy(alpha = THINKING_SCRIM)),
                    contentAlignment = Alignment.Center,
                ) {
                    TiopLoader(kind = LoaderKind.Thinking, atOnce = true)
                }
            }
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
