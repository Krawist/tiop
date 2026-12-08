package com.tiop.core.design.component

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.tiop.core.design.theme.TiopTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// The sheet stays open a moment after a choice, so that the user sees the option they touched being selected.
private const val CLOSE_DELAY_MILLIS = 150L

/**
 * A sheet for one choice among 3 to 8 [options], with the [selected] one ticked at opening. Touching an option
 * selects it at once with [onSelect], then closes the sheet: there is no confirm button.
 *
 * @param note A line under the options about what the choice changes; `null` for none.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> TiopSingleSelectSheet(
    title: String,
    options: List<SelectOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    note: String? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    TiopBottomSheet(
        title = title,
        subtitle = subtitle,
        onDismiss = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
    ) {
        TiopCard {
            options.forEach { option ->
                TiopSelectOption(
                    option = option,
                    selected = option.value == selected,
                    onClick = {
                        onSelect(option.value)
                        scope.launch {
                            delay(CLOSE_DELAY_MILLIS)
                            sheetState.hide()
                            onDismiss()
                        }
                    },
                )
            }
        }
        note?.let { Text(text = it, style = TiopTheme.type.caption, color = TiopTheme.inkMuted) }
    }
}
