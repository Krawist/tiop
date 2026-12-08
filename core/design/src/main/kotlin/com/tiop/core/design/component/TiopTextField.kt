package com.tiop.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

private val FieldHeight = 52.dp
private val FieldRadius = 14.dp
private val FieldPadding = 14.dp
private val LabelGap = 6.dp

/**
 * A text entry with its [label] above it: a 52 dp field, white with a quiet border in the Classic style, a glass
 * surface in the Glass style.
 *
 * @param placeholder Text shown while the field is empty; `null` for none.
 * @param suffix Unit written after the text, such as « kg »; `null` for none.
 * @param error Why the text is refused, written under the field in tomato; `null` while it is accepted.
 * @param keyboardType Keyboard to open, such as [KeyboardType.Decimal] for a weight.
 * @param secret Whether the text is a secret, such as a key: its characters are hidden and never suggested.
 * @param onDone What the keyboard's « OK » key does; `null` to only close the keyboard.
 */
@Composable
fun TiopTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    suffix: String? = null,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    secret: Boolean = false,
    onDone: (() -> Unit)? = null,
) {
    val palette = TiopTheme.palette
    val type = TiopTheme.type
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LabelGap)) {
        Text(text = label, style = type.label, color = TiopTheme.inkMuted)
        GlassSurface(shape = RoundedCornerShape(FieldRadius), modifier = Modifier.fillMaxWidth(), blur = false) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(FieldHeight)
                    .semantics { error?.let { error(it) } },
                textStyle = type.row.copy(color = palette.ink),
                singleLine = true,
                cursorBrush = SolidColor(palette.terracottaStrong),
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (secret) KeyboardType.Password else keyboardType,
                    autoCorrectEnabled = !secret,
                    imeAction = ImeAction.Done,
                ),
                visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardActions = KeyboardActions(onDone = onDone?.let { { it() } }),
                decorationBox = { field ->
                    Row(
                        modifier = Modifier.padding(horizontal = FieldPadding),
                        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (value.isEmpty()) {
                                placeholder?.let { Text(text = it, style = type.row, color = TiopTheme.inkMuted) }
                            }
                            field()
                        }
                        suffix?.let { Text(text = it, style = type.row, color = TiopTheme.inkMuted) }
                    }
                },
            )
        }
        error?.let { Text(text = it, style = type.caption, color = palette.tomatoInk) }
    }
}

@Preview
@Composable
private fun TiopTextFieldPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            Column(
                modifier = Modifier.padding(TiopSpacing.space4),
                verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
            ) {
                TiopTextField(value = "", onValueChange = {}, label = "Nom du lieu", placeholder = "Chez Mama Rose")
                TiopTextField(value = "72", onValueChange = {}, label = "Poids", suffix = "kg")
                TiopTextField(
                    value = "160",
                    onValueChange = {},
                    label = "Minimum",
                    suffix = "g",
                    error = "Le minimum dépasse le maximum.",
                )
            }
        }
    }
}
