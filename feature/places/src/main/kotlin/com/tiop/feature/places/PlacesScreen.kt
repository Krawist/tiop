package com.tiop.feature.places

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopFilterChip
import com.tiop.core.design.component.TiopPlaceRow
import com.tiop.core.design.component.TiopTextLink
import com.tiop.core.design.mascot.LoaderKind
import com.tiop.core.design.mascot.TiopLoader
import com.tiop.core.design.share.sendTiopFile
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import com.tiop.core.engine.place.GeoPoint
import com.tiop.feature.places.map.MapPin
import com.tiop.feature.places.map.PlaceMap
import io.github.krawist.design.glass.GlassScreen
import kotlinx.coroutines.launch

private val MapHeight = 240.dp

/** « Carte » with its view model; [onOpenPlace] opens the page of a place. */
@Composable
internal fun PlacesRoute(onOpenPlace: (String) -> Unit, viewModel: PlacesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val name = stringResource(R.string.places_share_name)
    PlacesScreen(
        state = state,
        onFilter = viewModel::onFilter,
        onOpenPlace = onOpenPlace,
        onShare = { scope.launch { context.sendTiopFile(text = viewModel.placesFile(), name = name) } },
    )
}

/**
 * « Où manger »: the map of the neighbourhood with the numbered places, the filter chips, then the places in the
 * same order, each giving its identifier to [onOpenPlace], and « Partager mes lieux » ([onShare]). A loader while they
 * load.
 */
@Composable
internal fun PlacesScreen(
    state: PlacesUiState,
    onFilter: (PlaceFilter) -> Unit,
    onOpenPlace: (String) -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().safeDrawingPadding(),
        contentPadding = PaddingValues(
            start = TiopSpacing.space5,
            end = TiopSpacing.space5,
            top = TiopSpacing.space6,
            bottom = TiopSpacing.bottomBarClearance,
        ),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
    ) {
        item(key = "title") {
            Text(
                text = stringResource(R.string.places_title),
                style = TiopTheme.type.title,
                color = TiopTheme.palette.ink,
                modifier = Modifier.semantics { heading() },
            )
        }
        when {
            state.loading -> item(key = "loading") {
                Box(modifier = Modifier.fillParentMaxWidth(), contentAlignment = Alignment.Center) {
                    TiopLoader(kind = LoaderKind.Thinking)
                }
            }
            !state.hasPlaces -> item(key = "empty") {
                Text(
                    text = stringResource(R.string.places_empty),
                    style = TiopTheme.type.body,
                    color = TiopTheme.inkMuted,
                )
            }
            else -> {
                item(key = "map") {
                    PlaceMap(
                        pins = state.places.map {
                            MapPin(number = it.number, position = it.position, toTry = it.toTry)
                        },
                        me = state.me,
                        centre = state.me ?: state.places.firstOrNull()?.position,
                        modifier = Modifier.fillMaxWidth().height(MapHeight),
                    )
                }
                item(key = "filters") { Filters(active = state.filters, onFilter = onFilter) }
                items(state.places, key = { it.id }) { place ->
                    TiopPlaceRow(
                        number = place.number,
                        name = place.name,
                        dishes = dishesText(place),
                        meta = placeMeta(minutes = place.minutes, open = place.open),
                        onClick = { onOpenPlace(place.id) },
                        toTryLabel = stringResource(R.string.places_to_try).takeIf { place.toTry },
                    )
                }
                item(key = "share") { TiopTextLink(text = stringResource(R.string.places_share), onClick = onShare) }
            }
        }
    }
}

/** Draws the filter chips, the [active] ones selected; touching one gives it to [onFilter]. */
@Composable
private fun Filters(active: Set<PlaceFilter>, onFilter: (PlaceFilter) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        PlaceFilter.entries.forEach { filter ->
            TiopFilterChip(
                label = stringResource(
                    when (filter) {
                        PlaceFilter.Open -> R.string.places_filter_open
                        PlaceFilter.Near -> R.string.places_filter_near
                        PlaceFilter.ToTry -> R.string.places_to_try
                    },
                ),
                selected = filter in active,
                onClick = { onFilter(filter) },
            )
        }
    }
}

@Preview(heightDp = 900)
@Composable
private fun PlacesScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            PlacesScreen(
                state = PlacesUiState(
                    loading = false,
                    me = null,
                    places = listOf(
                        ShownPlace(
                            number = 1,
                            id = "1",
                            name = "Chez Mama Rose",
                            position = GeoPoint(latitude = 3.848, longitude = 11.502),
                            toTry = false,
                            dishes = listOf("Poisson braisé", "Folong"),
                            priceFcfa = 2_000,
                            minutes = 5,
                            open = true,
                        ),
                    ),
                    hasPlaces = true,
                    filters = setOf(PlaceFilter.Open),
                ),
                onFilter = {},
                onOpenPlace = {},
                onShare = {},
            )
        }
    }
}
