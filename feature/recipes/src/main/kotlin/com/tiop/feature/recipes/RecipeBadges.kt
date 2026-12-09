package com.tiop.feature.recipes

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.R as DesignR
import com.tiop.core.design.component.TagTone
import com.tiop.core.design.component.TiopTag
import com.tiop.core.engine.recipe.RecipeHighlight

/** Draws what the fridge has of the dish [item]: « Tu as tout », or the main ingredients it lacks; nothing unknown. */
@Composable
internal fun FridgeBadge(item: RecipeItem) {
    item.missing?.let { missing ->
        TiopTag(
            text = if (missing == 0) {
                stringResource(R.string.recipes_have_all)
            } else {
                pluralStringResource(R.plurals.recipes_missing, missing, missing)
            },
            tone = toneOf(missing),
        )
    }
}

/** Draws the short badge of a card's photo: « Tu as tout », or « −1 » for the ingredients the fridge lacks. */
@Composable
internal fun FridgeShortBadge(item: RecipeItem) {
    item.missing?.let { missing ->
        TiopTag(
            text = if (missing == 0) stringResource(R.string.recipes_have_all) else "−$missing",
            tone = toneOf(missing),
        )
    }
}

/** Returns the colour of what the fridge lacks: green for nothing, amber for one ingredient, red for more. */
private fun toneOf(missing: Int): TagTone = when (missing) {
    0 -> TagTone.Green
    1 -> TagTone.Amber
    else -> TagTone.Red
}

/** Draws what stands out in one portion of the dish [item], with its status icon; nothing when nothing does. */
@Composable
internal fun HighlightBadge(item: RecipeItem) {
    item.highlight?.let { highlight ->
        val (text, tone, icon) = when (highlight) {
            RecipeHighlight.MuchFat -> Triple(R.string.recipes_much_fat, TagTone.Red, DesignR.drawable.ic_status_excess)
            RecipeHighlight.GoodProtein ->
                Triple(R.string.recipes_good_protein, TagTone.Green, DesignR.drawable.ic_status_good)
            RecipeHighlight.GoodVegetables ->
                Triple(R.string.recipes_good_vegetables, TagTone.Green, DesignR.drawable.ic_status_good)
            RecipeHighlight.FewVegetables ->
                Triple(R.string.recipes_few_vegetables, TagTone.Amber, DesignR.drawable.ic_status_not_enough)
            RecipeHighlight.Quick -> Triple(R.string.recipes_quick_badge, TagTone.Blue, null)
        }
        TiopTag(text = stringResource(text), tone = tone, icon = icon)
    }
}
