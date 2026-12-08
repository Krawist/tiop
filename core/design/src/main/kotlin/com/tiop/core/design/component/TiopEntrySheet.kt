package com.tiop.core.design.component

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import kotlinx.coroutines.launch

/**
 * A sheet to type one value, such as a first name, a weight or a key, starting from [initial], with the keyboard open.
 * « Enregistrer » gives the text to [onSave], which returns why it is refused, shown under the field, or `null` once
 * it is saved: the sheet then closes. The button waits while [onSave] works, such as while a key is checked.
 *
 * @param suffix Unit written after the value, such as « kg »; `null` for none.
 * @param keyboardType Keyboard to open, such as [KeyboardType.Decimal] for a weight.
 * @param secret Whether the value is a secret, such as a key: its characters are hidden.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TiopEntrySheet(
    title: String,
    initial: String,
    onSave: suspend (String) -> String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    suffix: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    secret: Boolean = false,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    TiopBottomSheet(title = title, onDismiss = onDismiss, modifier = modifier, sheetState = sheetState) {
        TiopSaveField(
            label = title,
            initial = initial,
            onSave = onSave,
            onSaved = {
                scope.launch {
                    sheetState.hide()
                    onDismiss()
                }
            },
            suffix = suffix,
            keyboardType = keyboardType,
            secret = secret,
        )
    }
}
