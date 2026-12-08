package com.tiop.feature.settings.health

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.tiop.core.design.component.TiopEntrySheet
import com.tiop.core.design.nutrition.decimalText
import com.tiop.feature.settings.R

/**
 * A sheet to enter one number of the profile, the [field], starting from [initial]. « Enregistrer » gives the text to
 * [onSave]: the sheet closes when it is accepted, and says which numbers are possible when it is not.
 */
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
    TiopEntrySheet(
        title = title,
        initial = initial,
        onSave = { text -> error.takeUnless { onSave(text) } },
        onDismiss = onDismiss,
        suffix = suffix,
        keyboardType = if (field == NumberField.Weight) KeyboardType.Decimal else KeyboardType.Number,
    )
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
