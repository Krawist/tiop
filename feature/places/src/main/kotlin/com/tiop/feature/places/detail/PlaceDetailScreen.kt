package com.tiop.feature.places.detail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.component.TiopButtonPair
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopEntrySheet
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopSection
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.mascot.LoaderKind
import com.tiop.core.design.mascot.TiopLoader
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.place.Place
import com.tiop.feature.places.R
import com.tiop.feature.places.map.MapPin
import com.tiop.feature.places.map.PlaceMap
import com.tiop.feature.places.priceText
import java.time.format.DateTimeFormatter

private val MapHeight = 140.dp

// The hours as the user reads them, such as « 7:00 ».
private val HourFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("H:mm")

/** « Fiche d'un lieu » with its view model; [onBack] leaves it, [onLogMeal] notes a meal bought there. */
@Composable
internal fun PlaceDetailRoute(
    onBack: () -> Unit,
    onLogMeal: (placeId: String) -> Unit,
    viewModel: PlaceDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var editing by rememberSaveable { mutableStateOf(false) }
    PlaceDetailScreen(
        state = state,
        onBack = onBack,
        onLogMeal = onLogMeal,
        onEditHours = { editing = true },
    )
    val shown = state as? PlaceDetailUiState.Shown
    if (editing && shown != null) {
        val error = stringResource(R.string.place_hours_error)
        TiopEntrySheet(
            title = stringResource(R.string.place_hours_sheet),
            initial = hoursRange(shown.summary.place).orEmpty(),
            onSave = { text -> error.takeUnless { viewModel.saveHours(text) } },
            onDismiss = { editing = false },
        )
    }
}

/**
 * « Fiche d'un lieu »: a small map, the name, whether it is open, how far it is and the visits of the month,
 * « Y aller » and « Noter un repas », the hours, then the dishes with their last price. A loader while it loads.
 */
@Composable
internal fun PlaceDetailScreen(
    state: PlaceDetailUiState?,
    onBack: () -> Unit,
    onLogMeal: (placeId: String) -> Unit,
    onEditHours: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().safeDrawingPadding(),
        contentPadding = PaddingValues(horizontal = TiopSpacing.space5, vertical = TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
    ) {
        item(key = "top") {
            TiopTopBar(
                title = stringResource(R.string.place_title),
                backLabel = stringResource(R.string.place_back),
                onBack = onBack,
            )
        }
        when (state) {
            null -> item(key = "loading") {
                Box(modifier = Modifier.fillParentMaxWidth(), contentAlignment = Alignment.Center) {
                    TiopLoader(kind = LoaderKind.Thinking)
                }
            }
            PlaceDetailUiState.Missing -> item(key = "missing") {
                Text(
                    text = stringResource(R.string.place_missing),
                    style = TiopTheme.type.body,
                    color = TiopTheme.inkMuted,
                )
            }
            is PlaceDetailUiState.Shown -> placeContent(state = state, onLogMeal = onLogMeal, onEditHours = onEditHours)
        }
    }
}

/** Adds the [state] of a place to the list, from its small map down to its dishes and prices. */
private fun LazyListScope.placeContent(
    state: PlaceDetailUiState.Shown,
    onLogMeal: (placeId: String) -> Unit,
    onEditHours: () -> Unit,
) {
    val place = state.summary.place
    item(key = "map") {
        PlaceMap(
            pins = listOf(MapPin(number = 1, position = place.position, toTry = place.toTry)),
            me = state.me,
            centre = place.position,
            modifier = Modifier.fillMaxWidth().height(MapHeight),
            interactive = false,
        )
    }
    item(key = "header") { PlaceHeader(state = state) }
    item(key = "actions") { PlaceActions(place = place, onLogMeal = onLogMeal) }
    item(key = "hours") {
        TiopCard {
            TiopListRow(
                label = stringResource(R.string.place_hours),
                value = hoursRange(place) ?: stringResource(R.string.place_hours_unknown),
                last = true,
                onClick = onEditHours,
            )
        }
    }
    if (state.summary.dishes.isNotEmpty()) item(key = "dishes") { DishPrices(state = state) }
    item(key = "note") {
        Text(text = stringResource(R.string.place_note), style = TiopTheme.type.caption, color = TiopTheme.inkMuted)
    }
}

/** Draws the name of the place, then whether it is open, how far it is and the visits of the month. */
@Composable
private fun PlaceHeader(state: PlaceDetailUiState.Shown) {
    val place = state.summary.place
    val parts = listOfNotNull(
        openText(place = place, open = state.open),
        state.minutes?.let { stringResource(R.string.place_walk, it) },
        state.visitsThisMonth.takeIf { it > 0 }?.let { pluralStringResource(R.plurals.place_visits, it, it) },
    )
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space1)) {
        Text(
            text = place.name,
            style = TiopTheme.type.title,
            color = TiopTheme.palette.ink,
            modifier = Modifier.semantics { heading() },
        )
        if (parts.isNotEmpty()) {
            Text(text = parts.joinToString(" · "), style = TiopTheme.type.bodySmall, color = TiopTheme.inkMuted)
        }
    }
}

/** Draws « Y aller », which opens the maps app on the [place], and « Noter un repas » bought there. */
@Composable
private fun PlaceActions(place: Place, onLogMeal: (placeId: String) -> Unit) {
    val context = LocalContext.current
    TiopButtonPair(
        primary = stringResource(R.string.place_go),
        onPrimary = {
            val position = "${place.position.latitude},${place.position.longitude}"
            val uri = Uri.parse("geo:$position?q=$position(${Uri.encode(place.name)})")
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        },
        secondary = stringResource(R.string.place_log_meal),
        onSecondary = { onLogMeal(place.id) },
    )
}

/** Draws « Plats et prix »: each dish bought at the place with its last price and when it was paid. */
@Composable
private fun DishPrices(state: PlaceDetailUiState.Shown) {
    val dateFormat = DateTimeFormatter.ofPattern("d MMM", LocalConfiguration.current.locales[0])
    TiopSection(title = stringResource(R.string.place_dishes)) {
        TiopCard {
            state.summary.dishes.forEachIndexed { index, dish ->
                TiopListRow(
                    label = dish.name,
                    subtitle = stringResource(R.string.place_last_price, dish.date.format(dateFormat)),
                    value = priceText(dish.priceFcfa),
                    last = index == state.summary.dishes.lastIndex,
                )
            }
        }
    }
}

/** Returns the hours of the [place], such as « 7:00 – 22:00 »; `null` when unknown. */
@Composable
private fun hoursRange(place: Place): String? {
    val opens = place.opensAt
    val closes = place.closesAt
    return if (opens != null && closes != null) {
        stringResource(R.string.place_hours_range, opens.format(HourFormat), closes.format(HourFormat))
    } else {
        null
    }
}

/** Returns « Ouvert jusqu'à 22:00 », or « Fermé · ouvre à 7:00 »; `null` when [open] is unknown. */
@Composable
private fun openText(place: Place, open: Boolean?): String? = when (open) {
    true -> place.closesAt?.let { stringResource(R.string.place_open_until, it.format(HourFormat)) }
    false -> place.opensAt?.let { stringResource(R.string.place_opens_at, it.format(HourFormat)) }
    null -> null
}
