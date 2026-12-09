package com.tiop.feature.nutrition.day

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.data.nutrition.DayMeal
import com.tiop.core.data.nutrition.DayReport
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopSection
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
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** « Ton bilan du jour » with its view model; [links] open what it leads to. */
@Composable
internal fun DaySummaryRoute(links: DaySummaryLinks, viewModel: DaySummaryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sheet by viewModel.nutrientSheet.collectAsStateWithLifecycle()
    DaySummaryScreen(state = state, sheet = sheet, links = links, onOpenNutrient = viewModel::onOpenNutrient)
}

/**
 * « Ton bilan du jour »: the day, the goal with « Changer », when it was sent to Samsung Health, the meals, each
 * opening its dish, then the figures of the day with what Tiop says of them; the [sheet] of the nutrient touched, which
 * [onOpenNutrient] opens and closes. A loader while it loads.
 */
@Composable
internal fun DaySummaryScreen(
    state: DaySummaryUiState?,
    sheet: OpenNutrient?,
    links: DaySummaryLinks,
    onOpenNutrient: (Nutrient?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().safeDrawingPadding(),
        contentPadding = PaddingValues(horizontal = TiopSpacing.space5, vertical = TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
    ) {
        item(key = "top") {
            TiopTopBar(
                title = stringResource(R.string.day_summary_title),
                backLabel = stringResource(R.string.nutrition_back),
                onBack = links.onBack,
            )
        }
        if (state == null) {
            item(key = "loading") {
                Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                    TiopLoader(kind = LoaderKind.Thinking)
                }
            }
        } else {
            val report = state.report
            item(key = "date") { DayTitle(date = state.date) }
            item(key = "goal") {
                GoalCard(
                    goal = report.goal,
                    sportDay = report.sportDay,
                    estimated = report.nutrition.estimated,
                    onChangeGoal = links.onChangeGoal,
                )
            }
            report.sentAt?.let { sent -> item(key = "sent") { SentLine(sentAt = sent) } }
            item(key = "figures") {
                DayFigures(state = state, onOpenDish = links.onOpenDish, onOpenNutrient = onOpenNutrient)
            }
        }
    }
    if (sheet != null && state != null) {
        NutrientSheet(
            open = sheet,
            nutrition = state.report.nutrition,
            period = stringResource(R.string.nutrition_period_day),
            onDismiss = { onOpenNutrient(null) },
        )
    }
}

/** Draws the [date] as a title, such as « Mardi 8 décembre ». */
@Composable
private fun DayTitle(date: LocalDate) {
    val locale = LocalConfiguration.current.locales[0]
    Text(
        text = date.format(DateTimeFormatter.ofPattern("EEEE d MMMM", locale)).replaceFirstChar {
            it.titlecase(locale)
        },
        style = TiopTheme.type.title,
        color = TiopTheme.palette.ink,
        modifier = Modifier.semantics { heading() },
    )
}

/** Draws « Envoyé à Samsung Health à 13:05 », for the time the day was last [sentAt]. */
@Composable
private fun SentLine(sentAt: Instant) {
    val time = sentAt.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm"))
    Text(
        text = stringResource(R.string.day_summary_sent, time),
        style = TiopTheme.type.bodySmall,
        color = TiopTheme.inkMuted,
    )
}

/**
 * Draws the meals of the day, each giving its dish and portions to [onOpenDish], then the figures of the day, each
 * given to [onOpenNutrient] when touched, or « Nutrition inconnue » when a meal does not tell, or that nothing was
 * recorded.
 */
@Composable
private fun DayFigures(
    state: DaySummaryUiState,
    onOpenDish: (dishId: String, portions: Double) -> Unit,
    onOpenNutrient: (Nutrient) -> Unit,
) {
    val report = state.report
    if (report.meals.isEmpty()) {
        Text(text = stringResource(R.string.day_summary_empty), style = TiopTheme.type.body, color = TiopTheme.inkMuted)
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4)) {
            TiopSection(title = stringResource(R.string.day_summary_meals)) {
                TiopCard {
                    report.meals.forEachIndexed { index, meal ->
                        TiopListRow(
                            label = meal.name ?: stringResource(R.string.day_summary_removed_dish),
                            value = portionsText(meal.portions),
                            last = index == report.meals.lastIndex,
                            onClick = meal.name?.let { { onOpenDish(meal.dishId, meal.portions) } },
                        )
                    }
                }
            }
            if (report.nutrition.amounts[Nutrient.Energy] == null) {
                UnknownNutrition(hint = stringResource(R.string.day_summary_unknown_hint))
            } else {
                NutritionSections(nutrition = report.nutrition, advice = state.advice, onOpenNutrient = onOpenNutrient)
            }
        }
    }
}

// The figures of the mockup, for the preview.
private const val PREVIEW_ENERGY = 2_180.0
private const val PREVIEW_PROTEIN = 96.0

@Preview(heightDp = 1400)
@Composable
private fun DaySummaryScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            DaySummaryScreen(
                sheet = null,
                onOpenNutrient = {},
                state = DaySummaryUiState(
                    date = LocalDate.parse("2026-12-08"),
                    report = DayReport(
                        meals = listOf(
                            DayMeal(dishId = "1", name = "Ndolè aux crevettes", portions = 1.0),
                            DayMeal(dishId = "2", name = "Beignets haricots", portions = 0.75),
                        ),
                        goal = NutritionGoal.Maintain,
                        sportDay = true,
                        nutrition = PortionNutrition(
                            amounts = mapOf(Nutrient.Energy to PREVIEW_ENERGY, Nutrient.Protein to PREVIEW_PROTEIN),
                            zones = mapOf(Nutrient.Energy to NutrientZone(min = 2_250.0, max = 2_750.0)),
                            statuses = mapOf(Nutrient.Energy to NutrientStatus.NotEnough),
                        ),
                        sentAt = Instant.parse("2026-12-08T12:05:00Z"),
                    ),
                    advice = NutritionAdvice.MissingEssential(Nutrient.Energy),
                ),
                links = DaySummaryLinks(onBack = {}, onChangeGoal = {}, onOpenDish = { _, _ -> }),
            )
        }
    }
}
