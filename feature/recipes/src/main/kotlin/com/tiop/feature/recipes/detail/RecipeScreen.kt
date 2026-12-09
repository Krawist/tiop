package com.tiop.feature.recipes.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopCookFab
import com.tiop.core.design.component.TiopSectionLabel
import com.tiop.core.design.component.TiopStepList
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.mascot.LoaderKind
import com.tiop.core.design.mascot.TiopCoachTip
import com.tiop.core.design.mascot.TiopLoader
import com.tiop.core.design.share.sendTiopFile
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.DishStep
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.RecipeOrigin
import com.tiop.core.engine.model.TiopStyle
import com.tiop.core.engine.normalize.ScaledLine
import com.tiop.core.engine.nutrition.PortionNutrition
import com.tiop.feature.recipes.R
import com.tiop.feature.recipes.adapt.AdaptSheet
import com.tiop.feature.recipes.collections.CollectionSheet
import com.tiop.feature.recipes.collections.CollectionsViewModel
import com.tiop.feature.recipes.sharing.ShareViewModel
import io.github.krawist.design.glass.GlassScreen
import kotlin.math.abs
import kotlinx.coroutines.launch

// The source of a recipe the model adapted from another.
private const val ADAPTED = "adapted"

// « Allons-y » floats 20 dp from the right and 28 dp from the bottom; the list keeps room under it.
private val FabEnd = 20.dp
private val FabBottom = 28.dp
private val FabRoom = 104.dp

// A scroll of a few pixels, such as a finger resting, does not move the button.
private const val SCROLL_SLOP = 4f

/** The page of the recipe of the dish [dishId] with its view model; [links] says what it opens. */
@Composable
internal fun RecipeRoute(
    dishId: String,
    links: RecipePageLinks,
    viewModel: RecipeViewModel = hiltViewModel(),
    share: ShareViewModel = hiltViewModel(),
    collections: CollectionsViewModel = hiltViewModel(),
    tip: RecipeTipViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val chosen by collections.uiState.collectAsStateWithLifecycle()
    val tipShown by tip.shown.collectAsStateWithLifecycle()
    // The wish chosen on the page, empty to let the user choose in the sheet; `null` while the sheet is closed.
    var adapting by rememberSaveable { mutableStateOf<String?>(null) }
    var collecting by rememberSaveable { mutableStateOf(false) }
    var sharing by rememberSaveable { mutableStateOf(false) }
    if (collecting) CollectionSheet(dishId = dishId, onDismiss = { collecting = false })
    (state as? RecipeUiState.Shown)?.takeIf { sharing }?.let {
        RecipeSharing(dishId = dishId, detail = it.detail, share = share, onDismiss = { sharing = false })
    }
    adapting?.let { wish ->
        AdaptSheet(
            wish = wish.ifEmpty { null },
            onOpenRecipe = {
                adapting = null
                links.onOpenRecipe(it)
            },
            onDismiss = { adapting = null },
        )
    }
    RecipeScreen(
        state = state,
        actions = RecipeActions(
            onBack = links.onBack,
            onOpenNutrition = links.onOpenNutrition,
            onOpenProfile = links.onOpenProfile,
            onFewerPeople = viewModel::onFewerPeople,
            onMorePeople = viewModel::onMorePeople,
            onCook = {
                (state as? RecipeUiState.Shown)?.let {
                    viewModel.onKeep()
                    links.onCook(it.detail.lineFactor, it.detail.people)
                }
            },
            onKeep = viewModel::onKeep,
            onAdapt = { adapting = it.orEmpty() },
            onCollect = { collecting = true },
            onShare = { sharing = true },
        ),
        collection = chosen.collections.firstOrNull { dishId in it.dishIds }?.name,
    )
    // The first recipe opened, Tiop shows what it can do with it.
    if (tipShown && state is RecipeUiState.Shown) {
        AdaptTip(
            onTry = {
                tip.onSeen()
                adapting = ""
            },
            onLater = tip::onSeen,
        )
    }
}

/** Draws « Partager la recette » of the dish [dishId] shown as [detail]; its Tiop file comes from [share]. */
@Composable
private fun RecipeSharing(dishId: String, detail: RecipeDetail, share: ShareViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    RecipeShareSheet(
        detail = detail,
        onShareFile = {
            scope.launch { share.recipeFile(dishId)?.let { context.sendTiopFile(text = it, name = detail.name) } }
        },
        onDismiss = onDismiss,
    )
}

/** Draws Tiop's tip about « Adapter avec l'IA »: [onTry] opens the sheet, [onLater] leaves it for later. */
@Composable
private fun AdaptTip(onTry: () -> Unit, onLater: () -> Unit) {
    TiopCoachTip(
        text = stringResource(R.string.recipe_tip_adapt),
        action = stringResource(R.string.recipe_tip_try),
        later = stringResource(R.string.recipe_tip_later),
        onAction = onTry,
        onDismiss = onLater,
    )
}

/**
 * The page of one recipe: its pictures, its name, what one portion brings to the day, the ingredients for the people
 * chosen, the steps, its source, then the tiles Source, Collection (naming the [collection] that holds it, `null` for
 * none) and Partager. « Allons-y » floats at the bottom right. A loader while it loads.
 */
@Composable
internal fun RecipeScreen(
    state: RecipeUiState?,
    actions: RecipeActions,
    collection: String?,
    modifier: Modifier = Modifier,
) {
    // « Allons-y » leaves while the user reads down the page, and comes back as soon as they scroll up.
    var fabShown by remember { mutableStateOf(true) }
    val scrolling = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (abs(available.y) > SCROLL_SLOP) fabShown = available.y > 0
                return Offset.Zero
            }
        }
    }
    Box(modifier = modifier.fillMaxSize().safeDrawingPadding().nestedScroll(scrolling)) {
        RecipeList(state = state, actions = actions, collection = collection)
        AnimatedVisibility(
            visible = state is RecipeUiState.Shown && fabShown,
            enter = TiopTheme.motion.fabEnter(),
            exit = TiopTheme.motion.fabExit(),
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = FabEnd, bottom = FabBottom),
        ) {
            TiopCookFab(
                text = stringResource(R.string.recipe_fab),
                contentDescription = stringResource(R.string.recipe_fab_description),
                onClick = actions.onCook,
            )
        }
    }
}

/** Draws the scrolling content of the recipe page, leaving room at its end for the floating « Allons-y ». */
@Composable
private fun RecipeList(state: RecipeUiState?, actions: RecipeActions, collection: String?) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = TiopSpacing.space5,
            end = TiopSpacing.space5,
            top = TiopSpacing.space4,
            bottom = FabRoom,
        ),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
    ) {
        item(key = "top") {
            TiopTopBar(
                title = stringResource(R.string.recipe_title),
                backLabel = stringResource(R.string.recipe_back),
                onBack = actions.onBack,
            )
        }
        when (state) {
            null -> item(key = "loading") {
                Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                    TiopLoader(kind = LoaderKind.Cooking)
                }
            }
            RecipeUiState.Missing -> item(key = "missing") {
                Text(
                    text = stringResource(R.string.recipe_missing),
                    style = TiopTheme.type.body,
                    color = TiopTheme.inkMuted,
                )
            }
            is RecipeUiState.Shown -> {
                val detail = state.detail
                item(key = "media") { RecipeMedia(detail = detail) }
                item(key = "header") { RecipeHeader(detail = detail) }
                // Dashes say nothing: the section is left out when the recipe's nutrition is unknown.
                if (detail.nutrition.amounts[Nutrient.Energy] != null) {
                    item(key = "nutrition") { RecipeNutrition(nutrition = detail.nutrition, actions = actions) }
                }
                item(key = "ingredients") {
                    RecipeIngredients(
                        detail = detail,
                        onFewerPeople = actions.onFewerPeople.takeIf { detail.people > 1 },
                        onMorePeople = actions.onMorePeople,
                    )
                }
                item(key = "adapt") { RecipeAdapt(onAdapt = actions.onAdapt) }
                if (detail.steps.isNotEmpty()) {
                    item(key = "steps-title") { TiopSectionLabel(text = stringResource(R.string.recipe_steps)) }
                    item(key = "steps") { TiopStepList(steps = detail.steps.map { it.text }) }
                }
                recipeEnd(detail = detail, actions = actions, collection = collection)
            }
        }
    }
}

/**
 * Adds the end of the page of the recipe of [detail]: its credit, the notice of a recipe not
 * kept yet, then the tiles Source, Collection (naming the [collection] that holds it) and Partager.
 */
private fun LazyListScope.recipeEnd(detail: RecipeDetail, actions: RecipeActions, collection: String?) {
    item(key = "source") { RecipeCredit(detail = detail) }
    if (detail.discovered) {
        item(key = "keep") { DiscoveredNotice(adapted = detail.origin?.source == ADAPTED, onKeep = actions.onKeep) }
    }
    item(key = "tiles") { RecipeTiles(detail = detail, actions = actions, collection = collection) }
}

// The figures of the mockup, for the preview.
private const val PREVIEW_ENERGY = 1_180.0
private const val PREVIEW_PROTEIN = 62.0

@Preview(heightDp = 1600)
@Composable
private fun RecipeScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            RecipeScreen(
                state = RecipeUiState.Shown(
                    RecipeDetail(
                        name = "Spaghettis sautés au thon",
                        minutes = 20,
                        keepsDays = 1,
                        photoUrl = null,
                        photoCredit = null,
                        videoUrl = "https://example.com",
                        kept = listOf("Piment"),
                        people = 1,
                        lineFactor = 1.0,
                        lines = listOf(
                            ScaledLine(name = "Spaghettis", amount = "100 g"),
                            ScaledLine(name = "Thon en boîte", amount = "1 boîte"),
                            ScaledLine(name = "Sel", amount = null),
                        ),
                        steps = listOf(
                            DishStep(text = "Fais cuire les spaghettis dans l'eau salée.", durationSeconds = null),
                            DishStep(text = "Sers chaud.", durationSeconds = null),
                        ),
                        nutrition = PortionNutrition(
                            amounts = mapOf(Nutrient.Energy to PREVIEW_ENERGY, Nutrient.Protein to PREVIEW_PROTEIN),
                            zones = mapOf(Nutrient.Energy to NutrientZone(min = 2_250.0, max = 2_750.0)),
                            statuses = mapOf(Nutrient.Energy to NutrientStatus.NotEnough),
                        ),
                        origin = RecipeOrigin(
                            source = "themealdb",
                            externalId = "52772",
                            url = "https://www.themealdb.com",
                            licence = null,
                            attribution = "TheMealDB",
                            revision = null,
                        ),
                        discovered = true,
                    ),
                ),
                actions = RecipeActions(
                    onBack = {},
                    onOpenNutrition = {},
                    onOpenProfile = {},
                    onFewerPeople = {},
                    onMorePeople = {},
                    onCook = {},
                    onKeep = {},
                    onAdapt = {},
                    onCollect = {},
                    onShare = {},
                ),
                collection = "Rapide",
            )
        }
    }
}
