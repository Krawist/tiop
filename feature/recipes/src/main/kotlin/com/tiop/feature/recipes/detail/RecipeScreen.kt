package com.tiop.feature.recipes.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.component.TiopSectionLabel
import com.tiop.core.design.component.TiopStepList
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.mascot.LoaderKind
import com.tiop.core.design.mascot.TiopLoader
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
import io.github.krawist.design.glass.GlassScreen

/**
 * The page of one recipe with its view model; [onOpenNutrition] opens the nutrition of one portion of the user, and
 * [onCook] starts the cooking of the dish with the factor of its quantities and the people it is for.
 */
@Composable
internal fun RecipeRoute(
    onBack: () -> Unit,
    onOpenNutrition: () -> Unit,
    onCook: (factor: Double, people: Int) -> Unit,
    viewModel: RecipeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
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
                item(key = "source") { RecipeSource(detail = detail) }
                if (detail.discovered) item(key = "keep") { DiscoveredNotice(onKeep = actions.onKeep) }
                item(key = "start") {
                    TiopPrimaryButton(text = stringResource(R.string.recipe_start), onClick = actions.onCook)
                }
            }
        }
    }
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
                ),
            )
        }
    }
}
