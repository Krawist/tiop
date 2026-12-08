package com.tiop.core.design.component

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
 * A field and its « Enregistrer » button, for one value typed in a sheet. « Enregistrer » gives the text to [onSave],
 * which returns why it is refused, shown under the field, or `null` once it is saved: [onSaved] is then called. The
 * button waits while [onSave] works, such as while a key is checked.
 *
 * @param placeholder Text shown while the field is empty; `null` for none.
 * @param suffix Unit written after the value, such as « kg »; `null` for none.
 * @param keyboardType Keyboard to open, such as [KeyboardType.Decimal] for a weight.
 * @param secret Whether the value is a secret, such as a key: its characters are hidden.
 * @param focus Whether the field takes the focus at once, opening the keyboard.
 */
@Composable
fun TiopSaveField(
    label: String,
    initial: String,
    onSave: suspend (String) -> String?,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    suffix: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    secret: Boolean = false,
    focus: Boolean = true,
) {
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    var text by remember { mutableStateOf(initial) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val save: () -> Unit = {
        scope.launch {
            saving = true
            error = onSave(text)
            saving = false
            if (error == null) onSaved()
        }
    }
    TiopTextField(
        value = text,
        onValueChange = {
            text = it
            error = null
        },
        label = label,
        modifier = modifier.focusRequester(focusRequester),
        placeholder = placeholder,
        suffix = suffix,
        error = error,
        keyboardType = keyboardType,
        secret = secret,
        onDone = { if (!saving && text.isNotBlank()) save() },
    )
    TiopPrimaryButton(
        text = stringResource(R.string.entry_save),
        onClick = save,
        enabled = !saving && text.isNotBlank(),
    )
    if (focus) LaunchedEffect(Unit) { focusRequester.requestFocus() }
}
