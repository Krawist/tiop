package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.NutrientStatus

/** Height of the chips of a list the user builds, such as « Jamais dans mes plats ». */
val ChipHeight = 36.dp

private val ChipPadding = 14.dp
private val ChipGap = 6.dp
private val CloseSize = 16.dp

/**
 * A food the user keeps out, such as « Piment »: a tomato pill with a cross. Touching it calls [onRemove]; TalkBack
 * reads [removeLabel], such as « Retirer piment ».
 */
@Composable
fun TiopRemovableChip(text: String, removeLabel: String, onRemove: () -> Unit, modifier: Modifier = Modifier) {
    // The tomato of an excess: soft on flour, tinted on glass, with its dark ink as text.
    val colors = TiopTheme.statusColors(NutrientStatus.Excess)
    Row(
        modifier = modifier
            .height(ChipHeight)
            .clip(CircleShape)
            .background(colors.background)
            .clickable(role = Role.Button, onClick = onRemove)
            .semantics(mergeDescendants = true) { contentDescription = removeLabel }
            .padding(horizontal = ChipPadding),
        horizontalArrangement = Arrangement.spacedBy(ChipGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = TiopTheme.type.label.copy(fontSize = TiopTheme.type.bodySmall.fontSize),
            color = colors.text,
        )
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = null,
            tint = colors.text,
            modifier = Modifier.size(CloseSize),
        )
    }
}
