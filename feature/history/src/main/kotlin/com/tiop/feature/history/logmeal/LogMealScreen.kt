package com.tiop.feature.history.logmeal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopAnswerButton
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.component.TiopSegmentedControl
import com.tiop.core.design.component.TiopTextField
import com.tiop.core.design.component.TiopTextLink
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.interaction.rememberSuccessFeedback
import com.tiop.core.design.mascot.LoaderKind
import com.tiop.core.design.mascot.TiopLoader
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.meal.PortionSize
import com.tiop.core.engine.model.TiopStyle
import com.tiop.feature.history.R
import io.github.krawist.design.glass.GlassScreen

/**
 * « Enregistrer un repas » with its view model and the [links] it opens; the dish of a packaged food scanned comes
 * back as [scannedDishId], chosen as bought.
 */
@Composable
internal fun LogMealRoute(links: LogMealLinks, scannedDishId: String?, viewModel: LogMealViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val success = rememberSuccessFeedback()
    LaunchedEffect(state.saved) {
        if (state.saved) {
            success()
            links.onSaved(state.chosen?.id)
        }
    }
    // Opened from « Photo du plat »: the camera opens once, right away.
    val takePhoto = rememberPlatePhoto(viewModel::onPhoto)
    var photoAsked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (viewModel.photoFirst && !photoAsked) {
            photoAsked = true
            takePhoto()
        }
    }
    LaunchedEffect(scannedDishId) {
        scannedDishId?.let {
            viewModel.onScannedDish(it)
            links.onScannedTaken()
        }
    }
    LogMealScreen(
        state = state,
        actions = viewModel,
        placeActions = viewModel.place,
        onClose = links.onClose,
        onScan = links.onScan,
    )
}

/**
 * « Enregistrer un repas »: « C'est bien {dish} ? » with the guess and another dish, « Autre chose… », the portion,
 * where it comes from and its price when bought, then « Enregistrer ».
 */
@Composable
internal fun LogMealScreen(
    state: LogMealUiState,
    actions: LogMealActions,
    placeActions: MealPlaceActions,
    onClose: () -> Unit,
    onScan: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = TiopSpacing.space5, vertical = TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
    ) {
        TiopTopBar(
            title = stringResource(R.string.log_meal_title),
            backLabel = stringResource(R.string.log_meal_close),
            onBack = onClose,
        )
        if (state.loading) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                TiopLoader(kind = LoaderKind.Thinking)
            }
        } else {
            MealForm(state = state, actions = actions, placeActions = placeActions, modifier = Modifier.weight(1f))
            TiopPrimaryButton(
                text = stringResource(R.string.log_meal_save),
                onClick = actions::onSave,
                enabled = state.chosen != null,
            )
        }
    }
    if (state.searching) OtherDishSheet(state = state, actions = actions, onScan = onScan)
}

/** Draws the question about the dish, the portion, where it comes from and its price when bought. */
@Composable
private fun MealForm(
    state: LogMealUiState,
    actions: LogMealActions,
    placeActions: MealPlaceActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
    ) {
        Question(state = state, actions = actions)
        Choice(
            label = stringResource(R.string.log_meal_portion),
            options = listOf(
                stringResource(R.string.log_meal_size_small),
                stringResource(R.string.log_meal_size_normal),
                stringResource(R.string.log_meal_size_large),
            ),
            selected = state.size.ordinal,
            onSelect = { actions.onSizeSelected(PortionSize.entries[it]) },
        )
        Choice(
            label = stringResource(R.string.log_meal_origin),
            options = listOf(
                stringResource(R.string.log_meal_homemade),
                stringResource(R.string.log_meal_bought),
            ),
            selected = if (state.bought) 1 else 0,
            onSelect = { actions.onBoughtSelected(it == 1) },
        )
        if (state.bought) {
            TiopTextField(
                value = state.price,
                onValueChange = actions::onPriceChange,
                label = stringResource(R.string.log_meal_price),
                suffix = stringResource(R.string.log_meal_price_suffix),
                keyboardType = KeyboardType.Number,
            )
            PlaceSection(place = state.place, actions = placeActions)
        }
    }
}

/** Draws the question about the dish, the answers, and « Autre chose… ». */
@Composable
private fun Question(state: LogMealUiState, actions: LogMealActions) {
    val guess = state.guess
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space1)) {
        Text(
            text = guess?.let { stringResource(R.string.log_meal_question, it.name) }
                ?: stringResource(R.string.log_meal_no_guess),
            style = TiopTheme.type.title,
            color = TiopTheme.palette.ink,
            modifier = Modifier.semantics { heading() },
        )
        state.reason?.let { reason ->
            Text(text = reasonText(reason), style = TiopTheme.type.bodySmall, color = TiopTheme.inkMuted)
        }
    }
    val answers = listOfNotNull(guess, state.other)
    if (answers.isNotEmpty()) {
        Row(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
            answers.forEach { answer ->
                TiopAnswerButton(
                    text = stringResource(
                        if (answer == guess) R.string.log_meal_yes else R.string.log_meal_no,
                        answer.name,
                    ),
                    selected = answer == state.chosen,
                    onClick = { actions.onChoose(answer) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
    TiopTextLink(text = stringResource(R.string.log_meal_other), onClick = { actions.onSearching(true) })
    PlatePhotoLink(recognizing = state.recognizing, taken = state.photoTaken, onPhoto = actions::onPhoto)
}

/** Returns the line that says why Tiop guesses the dish. */
@Composable
private fun reasonText(reason: GuessReason): String = stringResource(
    when (reason) {
        GuessReason.Cooked -> R.string.log_meal_reason_cooked
        GuessReason.Leftover -> R.string.log_meal_reason_leftover
        GuessReason.Frequent -> R.string.log_meal_reason_frequent
        GuessReason.Photo -> R.string.log_meal_reason_photo
    },
)

/** Draws a choice of the [options] under its [label], the [selected] one filled. */
@Composable
private fun Choice(label: String, options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        Text(text = label, style = TiopTheme.type.label, color = TiopTheme.inkMuted)
        TiopSegmentedControl(options = options, selected = selected, onSelect = onSelect)
    }
}

@Preview
@Composable
private fun LogMealScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            LogMealScreen(
                state = LogMealUiState(
                    loading = false,
                    guess = DishChoice(id = "1", name = "Ndolé"),
                    reason = GuessReason.Leftover,
                    other = DishChoice(id = "2", name = "Eru"),
                    chosen = DishChoice(id = "1", name = "Ndolé"),
                    size = PortionSize.Normal,
                    bought = true,
                    price = "1500",
                    place = MealPlace(
                        located = true,
                        locating = false,
                        position = null,
                        nearby = listOf(PlaceOption(id = "1", name = "Chez Mama Rose", minutes = 4)),
                        chosenId = "1",
                        newName = "",
                    ),
                    searching = false,
                    query = "",
                    results = emptyList(),
                    saved = false,
                    recognizing = false,
                    photoTaken = false,
                ),
                actions = PreviewLogMealActions,
                placeActions = PreviewMealPlaceActions,
                onClose = {},
            )
        }
    }
}

/** Actions that do nothing, for the previews. */
private object PreviewLogMealActions : LogMealActions {
    override fun onChoose(choice: DishChoice) = Unit

    override fun onSearching(open: Boolean) = Unit

    override fun onQueryChange(text: String) = Unit

    override fun onCreateDish() = Unit

    override fun onSizeSelected(size: PortionSize) = Unit

    override fun onBoughtSelected(bought: Boolean) = Unit

    override fun onPriceChange(text: String) = Unit

    override fun onSave() = Unit

    override fun onPhoto(photo: ByteArray) = Unit
}

/** Place actions that do nothing, for the previews. */
private object PreviewMealPlaceActions : MealPlaceActions {
    override fun onLocate() = Unit

    override fun onPlaceChosen(placeId: String?) = Unit

    override fun onPlaceNameChange(text: String) = Unit
}
