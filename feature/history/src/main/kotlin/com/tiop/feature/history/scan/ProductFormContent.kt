package com.tiop.feature.history.scan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.tiop.core.design.component.TiopFilterChip
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.component.TiopTextField
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.feature.history.R

/**
 * Draws what the user writes of a product Open Food Facts does not know: its name, its figures per 100 g as on its
 * label, one serving, and whether it is sweet; « Enregistrer » gives it to [onSave], which says whether it is valid.
 */
@Composable
internal fun ProductFormContent(
    form: ProductForm,
    onChange: (ProductForm) -> Unit,
    onSave: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    var nameMissing by remember { mutableStateOf(false) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
        Text(text = stringResource(R.string.scan_unknown), style = TiopTheme.type.body, color = TiopTheme.inkMuted)
        TiopTextField(
            value = form.name,
            onValueChange = { onChange(form.copy(name = it)) },
            label = stringResource(R.string.scan_name),
            error = stringResource(R.string.scan_name_missing).takeIf { nameMissing },
        )
        Text(text = stringResource(R.string.scan_per_100g), style = TiopTheme.type.label, color = TiopTheme.inkMuted)
        NumberField(R.string.scan_energy, form.energy, "kcal") { onChange(form.copy(energy = it)) }
        Row(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
            NumberField(R.string.scan_protein, form.protein, "g", Modifier.weight(1f)) {
                onChange(form.copy(protein = it))
            }
            NumberField(R.string.scan_fat, form.fat, "g", Modifier.weight(1f)) { onChange(form.copy(fat = it)) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
            NumberField(R.string.scan_carbohydrates, form.carbohydrates, "g", Modifier.weight(1f)) {
                onChange(form.copy(carbohydrates = it))
            }
            NumberField(R.string.scan_sugars, form.sugars, "g", Modifier.weight(1f)) {
                onChange(form.copy(sugars = it))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
            NumberField(R.string.scan_salt, form.salt, "g", Modifier.weight(1f)) { onChange(form.copy(salt = it)) }
            NumberField(R.string.scan_serving, form.servingGrams, "g", Modifier.weight(1f)) {
                onChange(form.copy(servingGrams = it))
            }
        }
        TiopFilterChip(
            label = stringResource(R.string.scan_sweet),
            selected = form.sweet,
            onClick = { onChange(form.copy(sweet = !form.sweet)) },
        )
        TiopPrimaryButton(text = stringResource(R.string.scan_save), onClick = { nameMissing = !onSave() })
    }
}

/** Draws a field of a figure of the label, labelled [label], with its [unit]; what is typed goes to [onChange]. */
@Composable
private fun NumberField(
    label: Int,
    value: String,
    unit: String,
    modifier: Modifier = Modifier,
    onChange: (String) -> Unit,
) {
    TiopTextField(
        value = value,
        onValueChange = onChange,
        label = stringResource(label),
        modifier = modifier,
        suffix = unit,
        keyboardType = KeyboardType.Decimal,
    )
}
