package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import io.github.krawist.design.glass.GlassScreen

private val HandleWidth = 40.dp
private val HandleHeight = 4.dp

// The handle is ink at 20 %, visible on flour and on glass alike.
private const val HANDLE_ALPHA = 0.2f

/**
 * A choice or an entry that does not need a screen of its own: a sheet with rounded top corners, a handle, a [title]
 * and an optional [subtitle] above its [content]. Flour in the Classic style; in the Glass style, the coloured backdrop
 * shows behind its content.
 *
 * @param title Title of the sheet; `null` when the [content] draws its own header, as a nutrient's sheet does.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TiopBottomSheet(
    title: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = TiopTheme.palette
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = TiopRadius.large, topEnd = TiopRadius.large),
        containerColor = palette.surface,
        dragHandle = null,
    ) {
        // A glass screen of its own: the sheet is drawn over the app, out of reach of the screen's backdrop.
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = TiopSpacing.space4)
                    .padding(bottom = TiopSpacing.space6),
                verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = TiopSpacing.space3)
                        .size(width = HandleWidth, height = HandleHeight)
                        .background(palette.ink.copy(alpha = HANDLE_ALPHA), CircleShape),
                )
                title?.let { sheetTitle ->
                    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space1)) {
                        Text(
                            text = sheetTitle,
                            style = TiopTheme.type.sheetTitle,
                            color = palette.ink,
                            modifier = Modifier.semantics { heading() },
                        )
                        subtitle?.let {
                            Text(text = it, style = TiopTheme.type.bodySmall, color = TiopTheme.inkMuted)
                        }
                    }
                }
                content()
            }
        }
    }
}
