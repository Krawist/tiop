package com.tiop.feature.settings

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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.ai.KeyCheck
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.SelectOption
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopEntrySheet
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopSection
import com.tiop.core.design.component.TiopSingleSelectSheet
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Cuisine
import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.Preparation
import com.tiop.core.engine.model.Sex
import com.tiop.core.engine.model.TiopStyle
import com.tiop.feature.settings.exclusions.exclusionsSummary
import io.github.krawist.design.glass.GlassScreen
import java.time.DayOfWeek

// Meals per day offered: 1, 2 or 3.
private val MealsPerDayChoices = 1..3

/** « Réglages » with the state of its [viewModel]. */
@Composable
internal fun SettingsRoute(links: SettingsLinks, viewModel: SettingsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(uiState = uiState, actions = viewModel, links = links)
}

/**
 * « Réglages »: « Toi » with the first name, the meals per day, the household, the base cuisine and « Santé et
 * nutrition », « Affichage » with the display style, « Rappels », and « Liens » with the state of Samsung Health; [links]
 * open the pages.
 */
@Composable
internal fun SettingsScreen(
    uiState: SettingsUiState,
    actions: SettingsActions,
    links: SettingsLinks,
    modifier: Modifier = Modifier,
) {
    var sheet by rememberSaveable { mutableStateOf<SettingsSheet?>(null) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            // A tab: room at the top as on the other tabs, and below for the floating bar.
            .padding(
                start = TiopSpacing.space4,
                end = TiopSpacing.space4,
                top = TiopSpacing.space6,
                bottom = TiopSpacing.bottomBarClearance,
            ),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space6),
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = TiopTheme.type.title,
            color = TiopTheme.palette.ink,
            modifier = Modifier.semantics { heading() },
        )
        YouSection(
            uiState = uiState,
            onOpen = { sheet = it },
            onOpenHealth = links.onOpenHealth,
            onOpenExclusions = links.onOpenExclusions,
        )
        TiopSection(title = stringResource(R.string.settings_display)) {
            TiopCard {
                TiopListRow(
                    label = stringResource(R.string.settings_style),
                    value = uiState.style?.let { styleName(it) },
                    last = true,
                    onClick = { sheet = SettingsSheet.Style },
                )
            }
        }
        TiopSection(title = stringResource(R.string.settings_reminders)) {
            TiopCard {
                TiopListRow(
                    label = stringResource(R.string.settings_reminders_times),
                    last = true,
                    onClick = links.onOpenReminders,
                )
            }
        }
        uiState.ai?.let { ai -> AiSection(ai = ai, onOpen = { sheet = it }) }
        LinksSection(profile = uiState.profile, onOpenHealth = links.onOpenHealth)
    }
    sheet?.let { SettingsSheetContent(sheet = it, uiState = uiState, actions = actions, onDismiss = { sheet = null }) }
}

/** Draws « Toi »: the rows the user sets about themselves, each opening its sheet with [onOpen]. */
@Composable
private fun YouSection(
    uiState: SettingsUiState,
    onOpen: (SettingsSheet) -> Unit,
    onOpenHealth: () -> Unit,
    onOpenExclusions: () -> Unit,
) {
    TiopSection(title = stringResource(R.string.settings_you)) {
        TiopCard {
            TiopListRow(
                label = stringResource(R.string.settings_first_name),
                value = uiState.firstName?.ifEmpty { stringResource(R.string.health_unknown) },
                onClick = { onOpen(SettingsSheet.FirstName) },
            )
            TiopListRow(
                label = stringResource(R.string.settings_meals_per_day),
                value = uiState.mealsPerDay?.toString(),
                onClick = { onOpen(SettingsSheet.MealsPerDay) },
            )
            TiopListRow(
                label = stringResource(R.string.settings_household),
                value = uiState.householdSize?.toString(),
                onClick = { onOpen(SettingsSheet.Household) },
            )
            TiopListRow(
                label = stringResource(R.string.settings_cuisine),
                value = uiState.baseCuisine?.let { cuisineName(it) },
                onClick = { onOpen(SettingsSheet.Cuisine) },
            )
            TiopListRow(
                label = stringResource(R.string.settings_exclusions),
                value = uiState.exclusions?.let { exclusionsSummary(it) },
                onClick = onOpenExclusions,
            )
            TiopListRow(
                label = stringResource(R.string.settings_health),
                value = uiState.profile?.let { profileSummary(it) },
                last = true,
                onClick = onOpenHealth,
            )
        }
    }
}

/** Draws the open [sheet], which saves through [actions] and closes with [onDismiss]. */
@Composable
private fun SettingsSheetContent(
    sheet: SettingsSheet,
    uiState: SettingsUiState,
    actions: SettingsActions,
    onDismiss: () -> Unit,
) {
    when (sheet) {
        SettingsSheet.FirstName -> TiopEntrySheet(
            title = stringResource(R.string.settings_first_name),
            initial = uiState.firstName.orEmpty(),
            onSave = { text -> null.also { actions.saveFirstName(text) } },
            onDismiss = onDismiss,
        )
        SettingsSheet.MealsPerDay -> TiopSingleSelectSheet(
            title = stringResource(R.string.settings_meals_per_day),
            options = MealsPerDayChoices.map { SelectOption(value = it, title = it.toString()) },
            selected = uiState.mealsPerDay ?: 1,
            onSelect = actions::onMealsPerDaySelected,
            onDismiss = onDismiss,
        )
        SettingsSheet.Household -> HouseholdSheet(
            initial = uiState.householdSize?.toString().orEmpty(),
            onSave = actions::saveHouseholdSize,
            onDismiss = onDismiss,
        )
        SettingsSheet.Cuisine -> TiopSingleSelectSheet(
            title = stringResource(R.string.settings_cuisine),
            subtitle = stringResource(R.string.settings_cuisine_subtitle),
            options = Cuisine.entries.map { SelectOption(value = it, title = cuisineName(it)) },
            selected = uiState.baseCuisine ?: Cuisine.Cameroonian,
            onSelect = actions::onBaseCuisineSelected,
            onDismiss = onDismiss,
        )
        SettingsSheet.Style -> TiopSingleSelectSheet(
            title = stringResource(R.string.settings_style),
            subtitle = stringResource(R.string.settings_style_sheet_subtitle),
            options = TiopStyle.entries.map { styleOption(it) },
            selected = uiState.style ?: TiopStyle.Classic,
            onSelect = actions::onStyleSelected,
            onDismiss = onDismiss,
        )
        SettingsSheet.Claude, SettingsSheet.Gemini, SettingsSheet.PhoneAi -> uiState.ai?.let {
            AiSheet(sheet = sheet, ai = it, actions = actions, onDismiss = onDismiss)
        }
    }
}

/** Draws the entry of the household size, refused outside [SettingsViewModel.HOUSEHOLD_RANGE]. */
@Composable
private fun HouseholdSheet(initial: String, onSave: (String) -> Boolean, onDismiss: () -> Unit) {
    val error = stringResource(
        R.string.settings_household_error,
        SettingsViewModel.HOUSEHOLD_RANGE.first,
        SettingsViewModel.HOUSEHOLD_RANGE.last,
    )
    TiopEntrySheet(
        title = stringResource(R.string.settings_household),
        initial = initial,
        onSave = { text -> error.takeUnless { onSave(text) } },
        onDismiss = onDismiss,
        keyboardType = KeyboardType.Number,
    )
}

/** Returns the name of the [cuisine], such as « Camerounaise ». */
@Composable
private fun cuisineName(cuisine: Cuisine): String = stringResource(
    when (cuisine) {
        Cuisine.Cameroonian -> R.string.cuisine_cameroonian
        Cuisine.WestAfrican -> R.string.cuisine_west_african
        Cuisine.International -> R.string.cuisine_international
    },
)

/** Draws « Liens »: whether the meals are sent to Samsung Health, a row that opens « Santé et nutrition ». */
@Composable
private fun LinksSection(profile: NutritionProfile?, onOpenHealth: () -> Unit) {
    TiopSection(title = stringResource(R.string.settings_links)) {
        TiopCard {
            TiopListRow(
                label = stringResource(R.string.settings_samsung_health),
                value = profile?.let {
                    val state = if (it.sendToHealthConnect) {
                        R.string.settings_samsung_health_on
                    } else {
                        R.string.settings_samsung_health_off
                    }
                    stringResource(state)
                },
                last = true,
                onClick = onOpenHealth,
            )
        }
    }
}

/** Returns the name the user reads for [style]. */
@Composable
private fun styleName(style: TiopStyle): String = when (style) {
    TiopStyle.Classic -> stringResource(R.string.settings_style_classic)
    TiopStyle.Glass -> stringResource(R.string.settings_style_glass)
}

/** Returns the choice of [style] in the sheet, with its name and what it looks like. */
@Composable
private fun styleOption(style: TiopStyle): SelectOption<TiopStyle> = SelectOption(
    value = style,
    title = styleName(style),
    subtitle = when (style) {
        TiopStyle.Classic -> stringResource(R.string.settings_style_classic_subtitle)
        TiopStyle.Glass -> stringResource(R.string.settings_style_glass_subtitle)
    },
)

@Preview(heightDp = 900)
@Composable
private fun SettingsScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            SettingsScreen(
                uiState = SettingsUiState(
                    style = style,
                    profile = NutritionProfile(
                        weightKg = 72.0,
                        heightCm = 174.0,
                        ageYears = 27,
                        sex = Sex.Male,
                        sportDays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.SATURDAY),
                        goal = NutritionGoal.Maintain,
                        sendToHealthConnect = true,
                    ),
                    firstName = "Krawist",
                    mealsPerDay = 1,
                    householdSize = 1,
                    baseCuisine = Cuisine.Cameroonian,
                    ai = AiSettings(hasClaudeKey = true, claudeModel = "claude-fable-5-2", hasGeminiKey = false),
                    exclusions = listOf(
                        Exclusion(
                            ingredientId = "piment",
                            ingredientName = "Piment",
                            preparation = null,
                            group = "Piment",
                        ),
                        Exclusion(
                            ingredientId = "oignon",
                            ingredientName = "Oignon",
                            preparation = Preparation.Raw,
                            group = "Oignon",
                        ),
                    ),
                ),
                actions = PreviewActions,
                links = SettingsLinks(onOpenHealth = {}, onOpenExclusions = {}, onOpenReminders = {}),
            )
        }
    }
}

// Actions that change nothing, for the preview.
@Suppress("TooManyFunctions")
private object PreviewActions : SettingsActions {
    override fun saveFirstName(text: String) = true

    override fun onMealsPerDaySelected(mealsPerDay: Int) = Unit

    override fun saveHouseholdSize(text: String) = true

    override fun onBaseCuisineSelected(cuisine: Cuisine) = Unit

    override suspend fun saveClaudeKey(text: String) = KeyCheck.Accepted

    override fun clearClaudeKey() = Unit

    override fun onClaudeModelSelected(model: String) = Unit

    override suspend fun saveGeminiKey(text: String) = KeyCheck.Accepted

    override fun clearGeminiKey() = Unit

    override fun onStyleSelected(style: TiopStyle) = Unit
}
