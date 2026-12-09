package com.tiop.feature.settings.health

import android.content.Intent
import android.os.Build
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.data.activity.ActivitySyncSchedule
import com.tiop.core.design.R as DesignR
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.SelectOption
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopMultiSelectSheet
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.component.TiopSettingsRow
import com.tiop.core.design.component.TiopSettingsSection
import com.tiop.core.design.component.TiopSingleSelectSheet
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.nutrition.TiopHealthSyncRow
import com.tiop.core.design.nutrition.decimalText
import com.tiop.core.design.nutrition.goalName
import com.tiop.core.design.nutrition.nutrientName
import com.tiop.core.design.nutrition.unitOf
import com.tiop.core.design.nutrition.zoneRange
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.Sex
import com.tiop.core.engine.model.TiopStyle
import com.tiop.core.engine.nutrition.NeedBasis
import com.tiop.feature.settings.R
import com.tiop.feature.settings.dayName
import com.tiop.feature.settings.goalEffect
import com.tiop.feature.settings.heightText
import com.tiop.feature.settings.sexName
import com.tiop.feature.settings.sportDaysText
import com.tiop.feature.settings.weightText
import io.github.krawist.design.glass.GlassScreen
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter

// The needs shown on the screen; the others are explained in the nutrient sheets.
private val ShownNeeds = listOf(Nutrient.Energy, Nutrient.Protein, Nutrient.Carbohydrates, Nutrient.Fat)

/** « Santé et nutrition » with the state of its [viewModel]. */
@Composable
internal fun HealthRoute(
    onBack: () -> Unit,
    viewModel: HealthViewModel = hiltViewModel(),
    habitsViewModel: HabitsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val habits by habitsViewModel.uiState.collectAsStateWithLifecycle()
    uiState?.let {
        HealthScreen(
            uiState = it,
            actions = viewModel,
            onBack = onBack,
            habits = { habits?.let { shown -> HabitsSection(habits = shown, actions = habitsViewModel) } },
        )
    }
}

/**
 * « Santé et nutrition »: « Ton profil », whose rows open an entry or a choice, « Tes besoins par jour », whose rows
 * explain how each need is computed, and « Samsung Health » with the switch that sends the meals.
 */
@Composable
internal fun HealthScreen(
    uiState: HealthUiState,
    actions: HealthActions,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    habits: @Composable () -> Unit = {},
) {
    var sheet by remember { mutableStateOf<HealthSheet?>(null) }
    val context = LocalContext.current
    // A line under the switch after a change: why sending did not start, or what stopping it keeps.
    var healthNote by remember { mutableStateOf<Int?>(null) }
    val requestHealthConnect = rememberHealthConnectRequest { granted ->
        when (granted) {
            true -> {
                actions.onSendToHealthConnectChanged(true)
                // The activity and the weight are read at once, with whatever the user allowed.
                ActivitySyncSchedule.schedule(context)
            }
            false -> healthNote = R.string.health_permission_refused
            null -> healthNote = R.string.health_connect_missing
        }
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(horizontal = TiopSpacing.space4, vertical = TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space6),
    ) {
        TiopTopBar(
            title = stringResource(R.string.settings_health),
            backLabel = stringResource(R.string.settings_back),
            onBack = onBack,
        )
        ProfileSection(profile = uiState.profile, onOpen = { sheet = it })
        habits()
        NeedsSection(
            zones = uiState.zones,
            adjusted = uiState.adjusted,
            custom = uiState.profile.goal == NutritionGoal.Custom,
            onOpen = { sheet = HealthSheet.Need(it) },
        )
        TiopSettingsSection(title = stringResource(R.string.health_samsung)) {
            TiopHealthSyncRow(
                checked = uiState.profile.sendToHealthConnect,
                sentAt = uiState.sentToday?.takeIf { uiState.profile.sendToHealthConnect }
                    ?.format(DateTimeFormatter.ofPattern("HH:mm")),
                onCheckedChange = { send ->
                    healthNote = if (send) null else R.string.health_sending_stopped
                    if (send) requestHealthConnect() else actions.onSendToHealthConnectChanged(false)
                },
            )
            healthNote?.let {
                Text(text = stringResource(it), style = TiopTheme.type.subtitle, color = TiopTheme.inkMuted)
            }
            TiopSecondaryButton(
                text = stringResource(R.string.health_open_health_connect),
                onClick = { openHealthConnect(context) },
            )
        }
    }
    sheet?.let { HealthSheetContent(sheet = it, uiState = uiState, actions = actions, onDismiss = { sheet = null }) }
}

/** Draws « Ton profil »: weight, height, age, sex, goal and sport days, each opening its sheet with [onOpen]. */
@Composable
private fun ProfileSection(profile: NutritionProfile, onOpen: (HealthSheet) -> Unit) {
    val unknown = stringResource(R.string.health_unknown)
    val palette = TiopTheme.palette
    TiopSettingsSection(title = stringResource(R.string.health_profile)) {
        TiopCard {
            TiopSettingsRow(
                label = stringResource(R.string.health_weight),
                icon = DesignR.drawable.ic_scale,
                tileColor = palette.blue,
                value = profile.weightKg?.let { weight ->
                    if (profile.weightFromHealth) {
                        stringResource(R.string.health_weight_from_health, weightText(weight))
                    } else {
                        weightText(weight)
                    }
                } ?: unknown,
                onClick = { onOpen(HealthSheet.Weight) },
            )
            TiopSettingsRow(
                label = stringResource(R.string.health_height),
                icon = DesignR.drawable.ic_ruler,
                tileColor = palette.blue,
                value = profile.heightCm?.let { heightText(it) } ?: unknown,
                onClick = { onOpen(HealthSheet.Height) },
            )
            TiopSettingsRow(
                label = stringResource(R.string.health_age),
                icon = DesignR.drawable.ic_cake,
                tileColor = palette.amber,
                value = profile.ageYears?.let { stringResource(R.string.health_age_value, it) } ?: unknown,
                onClick = { onOpen(HealthSheet.Age) },
            )
            TiopSettingsRow(
                label = stringResource(R.string.health_sex),
                icon = DesignR.drawable.ic_person,
                tileColor = palette.inkMuted,
                value = profile.sex?.let { sexName(it) } ?: unknown,
                onClick = { onOpen(HealthSheet.Sex) },
            )
            TiopSettingsRow(
                label = stringResource(R.string.health_goal),
                icon = DesignR.drawable.ic_target,
                tileColor = palette.green,
                value = goalName(profile.goal),
                onClick = { onOpen(HealthSheet.Goal) },
            )
            TiopSettingsRow(
                label = stringResource(R.string.health_sport),
                icon = DesignR.drawable.ic_run,
                tileColor = palette.red,
                value = sportDaysText(profile.sportDays),
                last = true,
                onClick = { onOpen(HealthSheet.Sport) },
            )
        }
    }
}

/**
 * Draws « Tes besoins par jour » from today's [zones], each row opening its explanation with [onOpen]. The rows of the
 * [adjusted] nutrients read « Ajusté »; under the [custom] goal, the caption says that a zone can be set.
 */
@Composable
private fun NeedsSection(
    zones: Map<Nutrient, NutrientZone>,
    adjusted: Set<Nutrient>,
    custom: Boolean,
    onOpen: (Nutrient) -> Unit,
) {
    TiopSettingsSection(title = stringResource(R.string.health_needs)) {
        if (ShownNeeds.all { it in zones }) {
            TiopCard {
                ShownNeeds.forEach { nutrient ->
                    val (icon, color) = needTile(nutrient)
                    TiopSettingsRow(
                        label = nutrientName(nutrient),
                        icon = icon,
                        tileColor = color,
                        value = zones[nutrient]?.let {
                            val range = zoneRange(zone = it, unit = unitOf(nutrient))
                            if (nutrient in adjusted) {
                                stringResource(R.string.health_need_adjusted_value, range)
                            } else {
                                range
                            }
                        },
                        last = nutrient == ShownNeeds.last(),
                        onClick = { onOpen(nutrient) },
                    )
                }
            }
            Text(
                text = stringResource(
                    if (custom) R.string.health_needs_caption_custom else R.string.health_needs_caption,
                ),
                style = TiopTheme.type.subtitle,
                color = TiopTheme.inkMuted,
            )
        } else {
            Text(
                text = stringResource(R.string.health_needs_missing_profile),
                style = TiopTheme.type.subtitle,
                color = TiopTheme.inkMuted,
            )
        }
    }
}

/** Returns the icon of the [nutrient]'s need and the colour of its tile, such as a flame on amber for the energy. */
@Composable
private fun needTile(nutrient: Nutrient): Pair<Int, Color> = when (nutrient) {
    Nutrient.Protein -> DesignR.drawable.ic_bowl to TiopTheme.palette.red
    Nutrient.Carbohydrates -> DesignR.drawable.ic_wheat to TiopTheme.palette.amber
    Nutrient.Fat -> DesignR.drawable.ic_drop to TiopTheme.palette.blue
    else -> DesignR.drawable.ic_flame to TiopTheme.palette.amber
}

/** Opens Health Connect, where the user sees what Tiop sent; nothing happens on a phone without it. */
private fun openHealthConnect(context: android.content.Context) {
    // Health Connect is part of Android from version 14; before, it is an app with its own action.
    val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        "android.health.connect.action.HEALTH_HOME_SETTINGS"
    } else {
        "androidx.health.ACTION_HEALTH_CONNECT_SETTINGS"
    }
    runCatching { context.startActivity(Intent(action)) }
}

/** Draws the open [sheet], which saves through [actions] and closes with [onDismiss]. */
@Composable
private fun HealthSheetContent(
    sheet: HealthSheet,
    uiState: HealthUiState,
    actions: HealthActions,
    onDismiss: () -> Unit,
) {
    val profile = uiState.profile
    when (sheet) {
        HealthSheet.Weight -> NumberSheet(
            field = NumberField.Weight,
            initial = profile.weightKg?.let { decimalText(it, decimals = 1) }.orEmpty(),
            onSave = actions::saveWeight,
            onDismiss = onDismiss,
        )
        HealthSheet.Height -> NumberSheet(
            field = NumberField.Height,
            initial = profile.heightCm?.let { decimalText(it, decimals = 0) }.orEmpty(),
            onSave = actions::saveHeight,
            onDismiss = onDismiss,
        )
        HealthSheet.Age -> NumberSheet(
            field = NumberField.Age,
            initial = profile.ageYears?.toString().orEmpty(),
            onSave = actions::saveAge,
            onDismiss = onDismiss,
        )
        HealthSheet.Goal -> GoalSheet(goal = profile.goal, onSelect = actions::onGoalSelected, onDismiss = onDismiss)
        HealthSheet.Sex -> TiopSingleSelectSheet(
            title = stringResource(R.string.health_sex),
            subtitle = stringResource(R.string.health_sex_subtitle),
            options = Sex.entries.map { SelectOption<Sex?>(value = it, title = sexName(it)) },
            selected = profile.sex,
            onSelect = { it?.let(actions::onSexSelected) },
            onDismiss = onDismiss,
        )
        HealthSheet.Sport -> TiopMultiSelectSheet(
            title = stringResource(R.string.health_sport),
            subtitle = stringResource(R.string.health_sport_subtitle),
            options = DayOfWeek.entries.map { SelectOption(value = it, title = dayName(it)) },
            selected = profile.sportDays,
            onConfirm = actions::onSportDaysSelected,
            onDismiss = onDismiss,
        )
        is HealthSheet.Need -> uiState.basis?.let {
            NeedSheet(
                nutrient = sheet.nutrient,
                basis = it,
                uiState = uiState,
                actions = actions,
                onDismiss = onDismiss,
            )
        }
    }
}

/** Draws « Ton objectif », the choice of the goal, with the current [goal] ticked. */
@Composable
private fun GoalSheet(goal: NutritionGoal, onSelect: (NutritionGoal) -> Unit, onDismiss: () -> Unit) {
    TiopSingleSelectSheet(
        title = stringResource(R.string.goal_sheet_title),
        subtitle = stringResource(R.string.goal_sheet_subtitle),
        note = stringResource(R.string.goal_sheet_note),
        options = NutritionGoal.entries.map {
            SelectOption(value = it, title = goalName(it), subtitle = goalEffect(it))
        },
        selected = goal,
        onSelect = onSelect,
        onDismiss = onDismiss,
    )
}

@Preview(heightDp = 1000)
@Composable
private fun HealthScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            HealthScreen(
                uiState = HealthUiState(
                    profile = NutritionProfile(
                        weightKg = 72.0,
                        heightCm = 174.0,
                        ageYears = 27,
                        sex = Sex.Male,
                        sportDays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.SATURDAY),
                        goal = NutritionGoal.Maintain,
                        sendToHealthConnect = true,
                    ),
                    zones = mapOf(
                        Nutrient.Energy to NutrientZone(min = 2_250.0, max = 2_750.0),
                        Nutrient.Protein to NutrientZone(min = 86.0, max = 158.0),
                        Nutrient.Carbohydrates to NutrientZone(min = 281.0, max = 375.0),
                        Nutrient.Fat to NutrientZone(min = 56.0, max = 97.0),
                    ),
                    basis = NeedBasis(
                        restingEnergy = 1_615.0,
                        sportDay = true,
                        activityFactor = 1.55,
                        activeCalories = null,
                        maintenanceEnergy = 2_503.0,
                        targetEnergy = 2_503.0,
                        weightKg = 72.0,
                        proteinPerKgMin = 1.2,
                        proteinPerKgMax = 2.2,
                    ),
                    adjusted = emptySet(),
                    sentToday = LocalTime.parse("19:42"),
                ),
                actions = PreviewActions,
                onBack = {},
            )
        }
    }
}

// Actions that change nothing, for the preview.
private object PreviewActions : HealthActions {
    override fun saveWeight(text: String) = true

    override fun saveHeight(text: String) = true

    override fun saveAge(text: String) = true

    override fun onGoalSelected(goal: NutritionGoal) = Unit

    override fun saveZone(nutrient: Nutrient, minText: String, maxText: String): ZoneError? = null

    override fun resetZone(nutrient: Nutrient) = Unit

    override fun onSexSelected(sex: Sex) = Unit

    override fun onSportDaysSelected(days: Set<DayOfWeek>) = Unit

    override fun onSendToHealthConnectChanged(send: Boolean) = Unit
}
