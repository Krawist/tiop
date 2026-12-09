package com.tiop.feature.nutrition.dish

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.data.nutrition.DishReport
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopSectionLabel
import com.tiop.core.design.component.TiopStepper
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.mascot.LoaderKind
import com.tiop.core.design.mascot.TiopLoader
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.TiopStyle
import com.tiop.core.engine.nutrition.NutritionAdvice
import com.tiop.core.engine.nutrition.PortionNutrition
import com.tiop.feature.nutrition.GoalCard
import com.tiop.feature.nutrition.NutrientSheet
import com.tiop.feature.nutrition.NutritionSections
import com.tiop.feature.nutrition.OpenNutrient
import com.tiop.feature.nutrition.R
import com.tiop.feature.nutrition.UnknownNutrition
import com.tiop.feature.nutrition.portionsText
import io.github.krawist.design.glass.GlassScreen

/** The nutrition page of one dish with its view model; [onChangeGoal] opens where the goal is set. */
@Composable
internal fun DishNutritionRoute(
    onBack: () -> Unit,
    onChangeGoal: () -> Unit,
    viewModel: DishNutritionViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sheet by viewModel.nutrientSheet.collectAsStateWithLifecycle()
    DishNutritionScreen(
        state = state,
        sheet = sheet,
        actions = DishNutritionActions(
            onBack = onBack,
            onChangeGoal = onChangeGoal,
            onFewerPortions = viewModel::onFewerPortions,
            onMorePortions = viewModel::onMorePortions,
            onOpenNutrient = viewModel::onOpenNutrient,
        ),
    )
}

/**
 * The nutrition page of one dish: the dish, the goal it is compared against with « Changer », the portions, then the
 * figures with what Tiop says of them, or « Nutrition inconnue » when its ingredients do not tell; the [sheet] of the
 * nutrient touched. A loader while it loads.
 */
@Composable
internal fun DishNutritionScreen(
    state: DishNutritionUiState?,
    sheet: OpenNutrient?,
    actions: DishNutritionActions,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().safeDrawingPadding(),
        contentPadding = PaddingValues(horizontal = TiopSpacing.space5, vertical = TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
    ) {
        item(key = "top") {
            TiopTopBar(
                title = stringResource(R.string.dish_nutrition_title),
                backLabel = stringResource(R.string.nutrition_back),
                onBack = actions.onBack,
            )
        }
        when (state) {
            null -> item(key = "loading") {
                Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                    TiopLoader(kind = LoaderKind.Thinking)
                }
            }
            DishNutritionUiState.Missing -> item(key = "missing") {
                Text(
                    text = stringResource(R.string.dish_nutrition_missing),
                    style = TiopTheme.type.body,
                    color = TiopTheme.inkMuted,
                )
            }
            is DishNutritionUiState.Shown -> {
                item(key = "header") { DishHeader(report = state.report, onChangeGoal = actions.onChangeGoal) }
                item(key = "portions") { PortionsRow(state = state, actions = actions) }
                item(key = "figures") {
                    if (state.report.known) {
                        NutritionSections(
                            nutrition = state.report.nutrition,
                            advice = state.advice,
                            onOpenNutrient = actions.onOpenNutrient,
                        )
                    } else {
                        UnknownNutrition(hint = stringResource(R.string.nutrition_unknown_hint))
                    }
                }
            }
        }
    }
    val shown = state as? DishNutritionUiState.Shown
    if (sheet != null && shown != null) {
        NutrientSheet(
            open = sheet,
            nutrition = shown.report.nutrition,
            period = stringResource(R.string.nutrition_period_portion),
            onDismiss = { actions.onOpenNutrient(null) },
        )
    }
}

/** Draws the name of the dish and the goal its figures are compared against, with « Changer ». */
@Composable
private fun DishHeader(report: DishReport, onChangeGoal: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
        Text(
            text = report.name,
            style = TiopTheme.type.title,
            color = TiopTheme.palette.ink,
            modifier = Modifier.semantics { heading() },
        )
        GoalCard(
            goal = report.goal,
            sportDay = report.sportDay,
            estimated = report.nutrition.estimated,
            onChangeGoal = onChangeGoal,
        )
    }
}

/** Draws « Ta portion » with the stepper that changes the portions shown. */
@Composable
private fun PortionsRow(state: DishNutritionUiState.Shown, actions: DishNutritionActions) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TiopSectionLabel(text = stringResource(R.string.nutrition_portion))
        TiopStepper(
            label = stringResource(R.string.nutrition_for, portionsText(state.portions)),
            onDecrease = actions.onFewerPortions.takeIf { state.canLower },
            onIncrease = actions.onMorePortions.takeIf { state.canRaise },
            descriptions = stringResource(R.string.nutrition_fewer_portions) to
                stringResource(R.string.nutrition_more_portions),
        )
    }
}

// The figures of the mockup, for the preview.
private const val PREVIEW_ENERGY = 780.0
private const val PREVIEW_PROTEIN = 42.0
private const val PREVIEW_SALT = 6.2

@Preview(heightDp = 1400)
@Composable
private fun DishNutritionScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            DishNutritionScreen(
                sheet = null,
                state = DishNutritionUiState.Shown(
                    report = DishReport(
                        name = "Ndolè aux crevettes",
                        goal = NutritionGoal.Maintain,
                        sportDay = true,
                        nutrition = PortionNutrition(
                            amounts = mapOf(
                                Nutrient.Energy to PREVIEW_ENERGY,
                                Nutrient.Protein to PREVIEW_PROTEIN,
                                Nutrient.Salt to PREVIEW_SALT,
                            ),
                            zones = mapOf(
                                Nutrient.Energy to NutrientZone(min = 2_250.0, max = 2_750.0),
                                Nutrient.Salt to NutrientZone(min = null, max = 5.0),
                            ),
                            statuses = mapOf(
                                Nutrient.Energy to NutrientStatus.NotEnough,
                                Nutrient.Salt to NutrientStatus.Excess,
                            ),
                        ),
                        known = true,
                    ),
                    portions = 1.0,
                    advice = NutritionAdvice.Excess(Nutrient.Salt),
                    canLower = true,
                    canRaise = true,
                ),
                actions = DishNutritionActions(
                    onBack = {},
                    onChangeGoal = {},
                    onFewerPortions = {},
                    onMorePortions = {},
                    onOpenNutrient = {},
                ),
            )
        }
    }
}
