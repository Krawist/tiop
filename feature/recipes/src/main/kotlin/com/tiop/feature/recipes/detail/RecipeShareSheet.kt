package com.tiop.feature.recipes.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.TiopBottomSheet
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.share.menuText
import com.tiop.core.design.share.sendMenu
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.engine.share.Menu
import com.tiop.feature.recipes.R

/**
 * « Partager la recette »: sends the recipe of [detail] as a message to the person who cooks it, or [onShareFile]
 * sends it as a Tiop file to a friend who has Tiop. [onDismiss] closes the sheet, which closes after either choice.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RecipeShareSheet(detail: RecipeDetail, onShareFile: () -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val text = menuText(
        Menu(
            dishName = detail.name,
            people = detail.people,
            days = 1,
            lines = detail.lines,
            steps = detail.steps.map { it.text },
            link = detail.origin?.url?.takeIf { it.isNotBlank() },
        ),
    )
    TiopBottomSheet(title = stringResource(R.string.share_recipe), onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
            TiopSecondaryButton(text = stringResource(R.string.recipe_send), onClick = {
                onDismiss()
                context.sendMenu(text)
            })
            TiopSecondaryButton(text = stringResource(R.string.recipe_share_file), onClick = {
                onDismiss()
                onShareFile()
            })
        }
    }
}
