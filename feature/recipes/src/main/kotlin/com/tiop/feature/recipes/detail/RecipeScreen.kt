package com.tiop.feature.recipes.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.component.TiopSectionLabel
import com.tiop.core.design.component.TiopStepList
import com.tiop.core.design.component.TiopTextLink
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.mascot.LoaderKind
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
import com.tiop.feature.recipes.sharing.ShareViewModel
import io.github.krawist.design.glass.GlassScreen
import kotlinx.coroutines.launch

// The source of a recipe the model adapted from another.
private const val ADAPTED = "adapted"

/**
 * The page of the recipe of the dish [dishId] with its view model; [onOpenNutrition] opens the nutrition of one
 * portion of the user, [onCook] starts the cooking of the dish with the factor of its quantities and the people it is
 * for, and [onOpenRecipe] opens a recipe adapted from it.
 */
@Composable
internal fun RecipeRoute(
    dishId: String,
    onBack: () -> Unit,
    onOpenNutrition: () -> Unit,
    onCook: (factor: Double, people: Int) -> Unit,
    onOpenRecipe: (String) -> Unit,
    viewModel: RecipeViewModel = hiltViewModel(),
    share: ShareViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var adapting by rememberSaveable { mutableStateOf(false) }
    var collecting by rememberSaveable { mutableStateOf(false) }
    if (collecting) CollectionSheet(dishId = dishId, onDismiss = { collecting = false })
    if (adapting) {
        AdaptSheet(
            onOpenRecipe = {
                adapting = false
                onOpenRecipe(it)
            },
            onDismiss = { adapting = false },
        )
    }
    RecipeScreen(
        state = state,
        actions = RecipeActions(
            onBack = onBack,
            onOpenNutrition = onOpenNutrition,
            onFewerPeople = viewModel::onFewerPeople,
            onMorePeople = viewModel::onMorePeople,
            onCook = {
                (state as? RecipeUiState.Shown)?.let {
                    viewModel.onKeep()
                    onCook(it.detail.lineFactor, it.detail.people)
                }
            },
            onKeep = viewModel::onKeep,
            onAdapt = { adapting = true },
            onCollect = { collecting = true },
            onShare = {
                scope.launch {
                    share.recipeFile(dishId)?.let { text ->
                        context.sendTiopFile(
                            text = text,
                            name = (state as? RecipeUiState.Shown)?.detail?.name ?: dishId,
                        )
                    }
                }
            },
        ),
    )
}

/**
 * The page of one recipe: its pictures, its name, what one portion brings to the day, the ingredients for the people
 * chosen, the steps, its source, then « Commencer la cuisson ». A loader while it loads.
 */
@Composable
internal fun RecipeScreen(state: RecipeUiState?, actions: RecipeActions, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize().safeDrawingPadding(),
        contentPadding = PaddingValues(horizontal = TiopSpacing.space5, vertical = TiopSpacing.space4),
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
                item(key = "nutrition") {
                    RecipeNutrition(nutrition = detail.nutrition, onOpen = actions.onOpenNutrition)
                }
                item(key = "ingredients") {
                    RecipeIngredients(
                        detail = detail,
                        onFewerPeople = actions.onFewerPeople.takeIf { detail.people > 1 },
                        onMorePeople = actions.onMorePeople,
                    )
                }
                if (detail.steps.isNotEmpty()) {
                    item(key = "steps-title") { TiopSectionLabel(text = stringResource(R.string.recipe_steps)) }
                    item(key = "steps") { TiopStepList(steps = detail.steps.map { it.text }) }
                }
                recipeEnd(detail = detail, actions = actions)
            }
        }
    }
}

/**
 * Adds the end of the page of the recipe of [detail]: its source, the notice of a recipe not kept yet, « Adapter avec
 * l'IA », then « Commencer la cuisson ».
 */
private fun LazyListScope.recipeEnd(detail: RecipeDetail, actions: RecipeActions) {
    item(key = "source") { RecipeSource(detail = detail) }
    if (detail.discovered) {
        item(key = "keep") { DiscoveredNotice(adapted = detail.origin?.source == ADAPTED, onKeep = actions.onKeep) }
    }
    item(key = "collect") {
        TiopTextLink(text = stringResource(R.string.collections_add), onClick = actions.onCollect)
    }
    item(key = "send") { SendMenuLink(detail = detail) }
    item(key = "share") { TiopTextLink(text = stringResource(R.string.share_recipe), onClick = actions.onShare) }
    item(key = "adapt") { TiopSecondaryButton(text = stringResource(R.string.adapt_button), onClick = actions.onAdapt) }
    item(key = "start") { TiopPrimaryButton(text = stringResource(R.string.recipe_start), onClick = actions.onCook) }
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
                    onFewerPeople = {},
                    onMorePeople = {},
                    onCook = {},
                    onKeep = {},
                    onAdapt = {},
                    onCollect = {},
                    onShare = {},
                ),
            )
        }
    }
}
