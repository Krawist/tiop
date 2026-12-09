package com.tiop.feature.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopTabSwitch
import com.tiop.core.design.mascot.LoaderKind
import com.tiop.core.design.mascot.TiopLoader
import com.tiop.core.design.share.sendTiopFile
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import com.tiop.feature.recipes.collections.CollectionChips
import com.tiop.feature.recipes.collections.CollectionsViewModel
import com.tiop.feature.recipes.sharing.ShareViewModel
import io.github.krawist.design.glass.GlassScreen
import kotlinx.coroutines.launch

/** « Recettes » with its view model; [onOpenRecipe] and [onCook] receive the dish touched. */
@Composable
internal fun RecipesRoute(
    links: RecipesLinks,
    viewModel: RecipesViewModel = hiltViewModel(),
    collections: CollectionsViewModel = hiltViewModel(),
    share: ShareViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // « Découvrir » opens the recipe it found once.
    LaunchedEffect(state.opened) {
        state.opened?.let {
            viewModel.onDiscoveredOpened()
            links.onOpenRecipe(it)
        }
    }
    val chosen by collections.uiState.collectAsStateWithLifecycle()
    RecipesScreen(
        state = state,
        actions = viewModel,
        links = links,
        collection = chosen.selected?.dishIds,
        collections = {
            CollectionChips(
                state = chosen,
                viewModel = collections,
                onShare = { collection ->
                    scope.launch {
                        share.collectionFile(collection.id)?.let {
                            context.sendTiopFile(text = it, name = collection.name)
                        }
                    }
                },
            )
        },
    )
}

/**
 * « Recettes »: « Pour toi » and « Toutes les recettes » behind a tab switch, above the floating bar. The two pages
 * slide into each other, and the user can swipe from one to the other.
 */
@Composable
internal fun RecipesScreen(
    state: RecipesUiState,
    actions: RecipesActions,
    links: RecipesLinks,
    modifier: Modifier = Modifier,
    collection: Set<String>? = null,
    collections: @Composable () -> Unit = {},
) {
    if (state.loading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            TiopLoader(kind = LoaderKind.Importing)
        }
    } else {
        val pager = rememberPagerState(initialPage = state.tab.ordinal) { RecipesTab.entries.size }
        // The pager and the tab switch follow each other: a swipe chooses the tab, a touch on the switch slides.
        LaunchedEffect(pager.settledPage) { actions.onTabSelected(RecipesTab.entries[pager.settledPage]) }
        LaunchedEffect(state.tab) {
            if (pager.currentPage !=
                state.tab.ordinal
            ) {
                pager.animateScrollToPage(state.tab.ordinal)
            }
        }
        Column(modifier = modifier.fillMaxSize().safeDrawingPadding()) {
            Column(
                modifier = Modifier.padding(
                    start = TiopSpacing.space5,
                    end = TiopSpacing.space5,
                    top = TiopSpacing.space6,
                ),
                verticalArrangement = Arrangement.spacedBy(ListGap),
            ) {
                Text(
                    text = stringResource(R.string.recipes_title),
                    style = TiopTheme.type.title,
                    color = TiopTheme.palette.ink,
                    modifier = Modifier.semantics { heading() },
                )
                TiopTabSwitch(
                    options = listOf(
                        stringResource(R.string.recipes_tab_for_you),
                        stringResource(R.string.recipes_tab_all),
                    ),
                    selected = state.tab.ordinal,
                    onSelect = { actions.onTabSelected(RecipesTab.entries[it]) },
                    position = pager.currentPage + pager.currentPageOffsetFraction,
                )
            }
            RecipesPages(
                pager = pager,
                state = state,
                actions = actions,
                links = links,
                collection = collection,
                collections = collections,
            )
        }
    }
}

/**
 * Draws the two pages of « Recettes » side by side in the [pager], each a list of its own; the [collection] chosen,
 * `null` for none, keeps its dishes in « Toutes les recettes », under the chips of [collections].
 */
@Composable
private fun RecipesPages(
    pager: PagerState,
    state: RecipesUiState,
    actions: RecipesActions,
    links: RecipesLinks,
    collection: Set<String>? = null,
    collections: @Composable () -> Unit = {},
) {
    HorizontalPager(state = pager, modifier = Modifier.fillMaxSize(), beyondViewportPageCount = 1) { page ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = TiopSpacing.space5,
                end = TiopSpacing.space5,
                top = ListGap,
                bottom = TiopSpacing.bottomBarClearance,
            ),
        ) {
            when (RecipesTab.entries[page]) {
                RecipesTab.ForYou -> forYouContent(
                    state = state,
                    actions = actions,
                    onOpenRecipe = links.onOpenRecipe,
                    onCook = links.onCook,
                    onOpenPantry = links.onOpenPantry,
                )
                RecipesTab.All -> allRecipesContent(
                    state = state,
                    actions = actions,
                    links = links,
                    collection = collection,
                    collections = collections,
                )
            }
        }
    }
}

// The space between two elements of the list. Each element adds it below itself, so that the rows of one card can
// follow each other without it.
private val ListGap = TiopSpacing.space5

/** Adds one element of the list with [key], followed by [gap]. */
internal fun LazyListScope.spacedItem(key: String, gap: Dp = ListGap, content: @Composable LazyItemScope.() -> Unit) =
    item(key = key) { Box(modifier = Modifier.padding(bottom = gap)) { content() } }

/** Returns the space that follows the last row of a card in the list. */
internal val cardGap: Dp = ListGap

@Preview(heightDp = 1200)
@Composable
private fun RecipesScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    val items = listOf(
        "Spaghettis sautés au thon",
        "Omelette, plantain et avocat",
        "Ndolé",
    ).mapIndexed { index, name ->
        RecipeItem(
            id = index.toString(),
            name = name,
            searchName = name.lowercase(),
            minutes = null,
            source = "themealdb",
            category = null,
            photoUrl = null,
            area = null,
            missing = index,
            highlight = null,
        )
    }
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            RecipesScreen(
                state = RecipesUiState(
                    loading = false,
                    tab = RecipesTab.ForYou,
                    pick = items[2],
                    thinking = false,
                    shelves = listOf(
                        RecipeShelf(shelf = Shelf.Fridge, items = items.takeLast(2)),
                        RecipeShelf(shelf = Shelf.Quick, items = items.take(2)),
                    ),
                    fridgeEmpty = false,
                    query = "",
                    filter = RecipeFilter.All,
                    found = emptyList(),
                    online = null,
                    onlineItems = emptyList(),
                    opened = null,
                ),
                actions = PreviewRecipesActions,
                links = RecipesLinks(onOpenRecipe = {}, onCook = {}, onOpenPantry = {}, onImport = {}),
            )
        }
    }
}

/** Actions that do nothing, for the previews. */
private object PreviewRecipesActions : RecipesActions {
    override fun onTabSelected(selected: RecipesTab) = Unit

    override fun onQueryChange(text: String) = Unit

    override fun onFilterSelected(selected: RecipeFilter) = Unit

    override fun onSurprise() = Unit

    override fun onSearchOnline() = Unit

    override fun onDiscover() = Unit

    override fun onDiscoveredOpened() = Unit
}
