package com.tiop.core.design.catalog

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.tiop.core.engine.model.TiopStyle

/** Both styles, so that one preview shows a component in each: `@PreviewParameter(TiopStyles::class)`. */
class TiopStyles : PreviewParameterProvider<TiopStyle> {
    override val values = TiopStyle.entries.asSequence()
}
