package com.tiop.feature.today.plan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.component.SelectOption
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.component.TiopSingleSelectSheet
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.share.menuText
import com.tiop.core.design.share.sendMenu
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.plan.PlanChoice
import com.tiop.core.engine.plan.PlanKind
import com.tiop.feature.today.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private const val TIOP = "tiop"
private const val SOMEONE = "someone"
private const val BUY = "buy"
private const val DISH = "dish:"

/** « Plan de la semaine » with its view model; [onBack] leaves it and [onOpenShopping] opens « Courses ». */
@Composable
internal fun PlanRoute(onBack: () -> Unit, onOpenShopping: () -> Unit, viewModel: PlanViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
    ) {
        TiopTopBar(
            title = stringResource(R.string.plan_title),
            backLabel = stringResource(R.string.plan_back),
            onBack = onBack,
        )
        Text(text = stringResource(R.string.plan_intro), style = TiopTheme.type.bodySmall, color = TiopTheme.inkMuted)
        state?.let { plan ->
            TiopCard {
                plan.days.forEachIndexed { index, row ->
                    TiopListRow(
                        label = dayLabel(row),
                        leading = dayName(row.day.date),
                        value = dayTag(row),
                        last = index == plan.days.lastIndex,
                        onClick = { viewModel.onChoosing(row.day.date) }.takeUnless { row.past },
                    )
                }
            }
            TiopSecondaryButton(text = stringResource(R.string.plan_shopping), onClick = onOpenShopping)
            plan.nextMenu?.let { menu ->
                val context = LocalContext.current
                val text = menuText(menu)
                val locale = LocalConfiguration.current.locales[0]
                val day = plan.nextMenuDate?.format(DateTimeFormatter.ofPattern("EEEE", locale)).orEmpty()
                TiopSecondaryButton(
                    text = stringResource(R.string.plan_send_menu, day),
                    onClick = { context.sendMenu(text) },
                )
            }
            if (plan.saturdayCoversSunday) {
                Text(
                    text = stringResource(R.string.plan_saturday),
                    style = TiopTheme.type.bodySmall,
                    color = TiopTheme.inkMuted,
                )
            }
        }
    }
    state?.let { plan ->
        plan.choosing?.let { date -> ChoiceSheet(plan = plan, date = date, viewModel = viewModel) }
    }
}

/** Draws the sheet of the day [date]: Tiop's proposal, someone cooks, buy, or another dish. */
@Composable
private fun ChoiceSheet(plan: PlanUiState, date: LocalDate, viewModel: PlanViewModel) {
    val row = plan.days.firstOrNull { it.day.date == date }
    val options = listOf(
        SelectOption(value = TIOP, title = stringResource(R.string.plan_choice_tiop)),
        SelectOption(value = SOMEONE, title = stringResource(R.string.plan_someone)),
    ) + plan.others.map { (suggestion, name) -> SelectOption(value = DISH + suggestion.dishId, title = name) } +
        listOfNotNull(
            row?.day?.dishId?.let {
                SelectOption(value = BUY, title = stringResource(R.string.plan_choice_buy, row.dishName))
            },
        )
    TiopSingleSelectSheet(
        title = dayName(date),
        options = options,
        selected = when {
            row?.day?.chosen != true -> TIOP
            row.day.kind == PlanKind.SomeoneCooks -> SOMEONE
            row.day.kind == PlanKind.Buy -> BUY
            else -> DISH + row.day.dishId
        },
        onSelect = { value ->
            viewModel.onChoose(
                when {
                    value == SOMEONE -> PlanChoice(kind = PlanKind.SomeoneCooks, dishId = null)
                    value == BUY -> PlanChoice(kind = PlanKind.Buy, dishId = row?.day?.dishId)
                    value.startsWith(DISH) -> PlanChoice(kind = PlanKind.Cook, dishId = value.removePrefix(DISH))
                    else -> null
                },
            )
        },
        onDismiss = { viewModel.onChoosing(null) },
    )
}

/** Returns the short name of the day of [date], such as « Lun. ». */
@Composable
private fun dayName(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("EEE", LocalConfiguration.current.locales[0])).replaceFirstChar {
        it.uppercase()
    }

/** Returns what a day of the plan says: its dish and for how many days, its leftovers, or that someone cooks. */
@Composable
private fun dayLabel(row: PlanDayRow): String = when (row.day.kind) {
    PlanKind.SomeoneCooks -> stringResource(R.string.plan_someone)
    PlanKind.Leftover -> stringResource(R.string.plan_leftover, row.dishName)
    PlanKind.Cook -> if (row.day.days > 1) {
        stringResource(R.string.plan_cook_days, row.dishName, row.day.days)
    } else {
        row.dishName
    }
    PlanKind.Buy, PlanKind.Eaten -> row.dishName
}

/** Returns the tag of a day of the plan, such as « 15 min », « Restes » or « À acheter »; `null` for none. */
@Composable
private fun dayTag(row: PlanDayRow): String? = when (row.day.kind) {
    PlanKind.Cook -> row.day.minutes?.let { stringResource(R.string.plan_minutes, it) }
        ?: stringResource(R.string.plan_tag_cook)
    PlanKind.Leftover -> stringResource(R.string.plan_tag_leftover)
    PlanKind.Buy -> stringResource(R.string.plan_tag_buy)
    PlanKind.Eaten -> stringResource(R.string.plan_tag_eaten)
    PlanKind.SomeoneCooks -> null
}
