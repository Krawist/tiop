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
 * A sheet to type one value, such as a first name or a weight, starting from [initial], with the keyboard open.
 * « Enregistrer » gives the text to [onSave]: the sheet closes when it is accepted, and shows [error] under the field
 * when it is not.
 *
 * @param suffix Unit written after the value, such as « kg »; `null` for none.
 * @param keyboardType Keyboard to open, such as [KeyboardType.Decimal] for a weight.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TiopEntrySheet(
    title: String,
    initial: String,
    error: String,
    onSave: (String) -> Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    suffix: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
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
    TiopBottomSheet(title = title, onDismiss = onDismiss, modifier = modifier, sheetState = sheetState) {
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
            keyboardType = keyboardType,
            onDone = { save() },
        )
        TiopPrimaryButton(text = stringResource(R.string.entry_save), onClick = { save() })
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
}
