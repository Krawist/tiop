package com.tiop.feature.settings.health

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.tiop.core.design.component.TiopBottomSheet
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.component.TiopTextField
import com.tiop.feature.settings.R
import com.tiop.feature.settings.decimalText
import kotlinx.coroutines.launch

/**
 * A sheet to enter one number of the profile, the [field], starting from [initial]. « Enregistrer » gives the text to
 * [onSave]: the sheet closes when it is accepted, and says which numbers are possible when it is not.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NumberSheet(field: NumberField, initial: String, onSave: (String) -> Boolean, onDismiss: () -> Unit) {
    val title = stringResource(
        when (field) {
            NumberField.Weight -> R.string.health_weight
            NumberField.Height -> R.string.health_height
            NumberField.Age -> R.string.health_age
        },
    )
    val suffix = stringResource(
        when (field) {
            NumberField.Weight -> R.string.health_weight_unit
            NumberField.Height -> R.string.health_height_unit
            NumberField.Age -> R.string.health_age_unit
        },
    )
    val error = rangeError(field)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val focus = remember { FocusRequester() }
    var text by remember { mutableStateOf(initial) }
    var refused by remember { mutableStateOf(false) }
    val save = {
        refused = !onSave(text)
        if (!refused) {
            scope.launch {
                sheetState.hide()
                onDismiss()
            }
        }
    }
    TiopBottomSheet(title = title, onDismiss = onDismiss, sheetState = sheetState) {
        TiopTextField(
            value = text,
            onValueChange = {
                text = it
                refused = false
            },
            label = title,
            modifier = Modifier.focusRequester(focus),
            suffix = suffix,
            error = error.takeIf { refused },
            keyboardType = if (field == NumberField.Weight) KeyboardType.Decimal else KeyboardType.Number,
            onDone = { save() },
        )
        TiopPrimaryButton(text = stringResource(R.string.health_save), onClick = { save() })
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
}

/** Returns the sentence that gives the numbers possible in the [field], such as « Un poids entre 30 et 300 kg ». */
@Composable
private fun rangeError(field: NumberField): String {
    val (message, range) = when (field) {
        NumberField.Weight -> R.string.health_weight_error to HealthViewModel.WEIGHT_RANGE
        NumberField.Height -> R.string.health_height_error to HealthViewModel.HEIGHT_RANGE
        NumberField.Age -> R.string.health_age_error to HealthViewModel.AGE_RANGE
    }
    return stringResource(
        message,
        decimalText(range.start, decimals = 0),
        decimalText(range.endInclusive, decimals = 0),
    )
}
