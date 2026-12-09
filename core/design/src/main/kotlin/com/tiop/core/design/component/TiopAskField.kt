package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.theme.LocalAccent
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

private val FieldHeight = 52.dp
private val FieldPadding = 16.dp
private val MicIconSize = 22.dp

/**
 * Where the user tells Tiop something, typed or dictated: a 52 dp pill field, then a round 52 dp microphone in the
 * accent of the day. The keyboard's send key gives the text to [onSubmit].
 *
 * @param labels The placeholder of the field, such as « thon, œufs, 25 min », and what the microphone does, read by
 *   TalkBack.
 * @param onDictate Starts the dictation; `null` hides the microphone, on a phone that cannot dictate.
 */
@Composable
fun TiopAskField(
    value: String,
    onValueChange: (String) -> Unit,
    labels: Pair<String, String>,
    onSubmit: () -> Unit,
    onDictate: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val palette = TiopTheme.palette
    val accent = LocalAccent.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlassSurface(shape = CircleShape, modifier = Modifier.weight(1f).height(FieldHeight), blur = false) {
            Box(
                modifier = Modifier.fillMaxWidth().height(FieldHeight).padding(horizontal = FieldPadding),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isEmpty()) {
                    Text(text = labels.first, style = TiopTheme.type.row, color = TiopTheme.inkMuted, maxLines = 1)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TiopTheme.type.row.copy(color = palette.ink),
                    cursorBrush = SolidColor(palette.greenStrong),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSubmit() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        onDictate?.let { dictate ->
            Box(
                modifier = Modifier
                    .size(FieldHeight)
                    .clip(CircleShape)
                    .background(accent.fill)
                    .tiopClickable(role = Role.Button, onClick = dictate),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_mic),
                    contentDescription = labels.second,
                    tint = palette.ink,
                    modifier = Modifier.size(MicIconSize),
                )
            }
        }
    }
}

@Preview
@Composable
private fun TiopAskFieldPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopAskField(
                value = "",
                onValueChange = {},
                labels = "thon, œufs, plantain, 25 min" to "Dicter",
                onSubmit = {},
                onDictate = {},
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
