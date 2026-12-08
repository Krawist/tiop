package com.tiop.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.R
import com.tiop.core.design.theme.TiopSpacing
import kotlinx.coroutines.launch

// The footer gives a third of its width to « Effacer » and two thirds to « Valider ».
private const val CLEAR_WEIGHT = 1f
private const val CONFIRM_WEIGHT = 2f

/**
 * A sheet to tick several [options], with the [selected] ones ticked at opening. Its fixed footer has « Effacer »,
 * which unticks everything, and « Valider · n », which gives the ticked values to [onConfirm] and closes the sheet; it
 * stays disabled while nothing changed. Closing the sheet another way drops the changes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> TiopMultiSelectSheet(
    title: String,
    options: List<SelectOption<T>>,
    selected: Set<T>,
    onConfirm: (Set<T>) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var ticked by remember { mutableStateOf(selected) }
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
                    selected = option.value in ticked,
                    onClick = { ticked = if (option.value in ticked) ticked - option.value else ticked + option.value },
                    multiple = true,
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
            TiopSecondaryButton(
                text = stringResource(R.string.select_clear),
                onClick = { ticked = emptySet() },
                modifier = Modifier.weight(CLEAR_WEIGHT),
            )
            TiopPrimaryButton(
                text = stringResource(R.string.select_confirm, ticked.size),
                onClick = {
                    onConfirm(ticked)
                    scope.launch {
                        sheetState.hide()
                        onDismiss()
                    }
                },
                modifier = Modifier.weight(CONFIRM_WEIGHT),
                enabled = ticked != selected,
            )
        }
    }
}
