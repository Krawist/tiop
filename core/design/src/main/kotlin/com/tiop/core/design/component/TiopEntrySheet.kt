package com.tiop.core.design.component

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
import com.tiop.core.design.R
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
    val focus = remember { FocusRequester() }
    var text by remember { mutableStateOf(initial) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val save: () -> Unit = {
        scope.launch {
            saving = true
            error = onSave(text)
            saving = false
            if (error == null) {
                sheetState.hide()
                onDismiss()
            }
        }
    }
    TiopBottomSheet(title = title, onDismiss = onDismiss, modifier = modifier, sheetState = sheetState) {
        TiopTextField(
            value = text,
            onValueChange = {
                text = it
                error = null
            },
            label = title,
            modifier = Modifier.focusRequester(focus),
            suffix = suffix,
            error = error,
            keyboardType = keyboardType,
            secret = secret,
            onDone = { if (!saving) save() },
        )
        TiopPrimaryButton(text = stringResource(R.string.entry_save), onClick = save, enabled = !saving)
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
}
