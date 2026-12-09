package com.tiop.feature.places.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.component.TiopBottomSheet
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.component.TiopTextField
import com.tiop.core.design.permission.rememberLocationRequest
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.feature.places.R

/**
 * « Ajouter un lieu »: the user names the place where they are, and Tiop keeps it there as a place to try; [onAdded]
 * receives it once saved, [onDismiss] closes the sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlaceSheet(onAdded: (placeId: String) -> Unit, onDismiss: () -> Unit) {
    AddPlaceContent(onAdded = onAdded, onDismiss = onDismiss)
}

/** Draws « Ajouter un lieu » with its view model. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddPlaceContent(
    onAdded: (String) -> Unit,
    onDismiss: () -> Unit,
    viewModel: AddPlaceViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.addedId) {
        state.addedId?.let {
            onDismiss()
            onAdded(it)
        }
    }
    val locate = rememberLocationRequest(then = viewModel::onAdd)
    TiopBottomSheet(
        title = stringResource(R.string.add_place_title),
        subtitle = stringResource(R.string.add_place_subtitle),
        onDismiss = onDismiss,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4)) {
            TiopTextField(
                value = state.name,
                onValueChange = viewModel::onNameChange,
                label = stringResource(R.string.add_place_name),
                placeholder = stringResource(R.string.add_place_placeholder),
            )
            if (state.noPosition) {
                Text(
                    text = stringResource(R.string.add_place_no_position),
                    style = TiopTheme.type.bodySmall,
                    color = TiopTheme.palette.redInk,
                )
            }
            TiopPrimaryButton(
                text = stringResource(if (state.saving) R.string.add_place_saving else R.string.add_place_here),
                onClick = locate,
                enabled = state.name.isNotBlank() && !state.saving,
            )
        }
    }
}
