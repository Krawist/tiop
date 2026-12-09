package com.tiop.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.tiop.core.data.pantry.QuickDish
import com.tiop.core.design.R as DesignR
import com.tiop.core.design.component.RecipeCardWidth
import com.tiop.core.design.component.RecipeDisplay
import com.tiop.core.design.component.TagTone
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopIconRow
import com.tiop.core.design.component.TiopPromptCard
import com.tiop.core.design.component.TiopRecipeCard
import com.tiop.core.design.component.TiopSectionHeader
import com.tiop.core.design.component.TiopTipCard
import com.tiop.core.design.component.priceText
import com.tiop.core.design.interaction.appear
import com.tiop.core.design.nutrition.nutrientName
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.engine.tip.NutritionTip
import java.time.LocalDate

/**
 * Draws « Tu as déjà mangé ? » until a main meal is logged today, which [onLogMeal] opens; then the day so far, its
 * [meals] and their [energy], which [onOpenDay] opens.
 */
@Composable
internal fun MealPrompt(meals: Int, energy: Double?, onLogMeal: () -> Unit, onOpenDay: () -> Unit) {
    if (meals == 0) {
        TiopPromptCard(
            title = stringResource(R.string.today_ate_title),
            text = stringResource(R.string.today_ate_text),
            action = stringResource(R.string.today_ate),
            onAction = onLogMeal,
        )
    } else {
        TiopPromptCard(
            title = stringResource(R.string.today_glance_title),
            text = glanceText(meals = meals, energy = energy),
            action = stringResource(R.string.today_glance_action),
            onAction = onOpenDay,
        )
    }
}

/** Draws « Il te reste »: each of the [leftovers] with its portions and until when, seen on [today]. */
@Composable
internal fun LeftoversSection(leftovers: List<LeftoverLine>, today: LocalDate, onEat: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        TiopSectionHeader(title = stringResource(R.string.today_leftovers_title))
        TiopCard {
            leftovers.forEachIndexed { index, leftover ->
                TiopIconRow(
                    icon = DesignR.drawable.ic_leftover,
                    tone = TagTone.Amber,
                    title = stringResource(
                        R.string.today_leftover_line,
                        leftover.name,
                        portionsText(leftover.portions),
                    ),
                    subtitle = leftoverDeadline(goodUntil = leftover.goodUntil, today = today),
                    onClick = onEat,
                    last = index == leftovers.lastIndex,
                )
            }
        }
    }
}

/** Draws « Vite fait »: the [dishes] in a row of cards, each opened by [onOpen]; « Tout voir » calls [onSeeAll]. */
@Composable
internal fun QuickSection(dishes: List<QuickDish>, onOpen: (String) -> Unit, onSeeAll: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        TiopSectionHeader(
            title = stringResource(R.string.today_quick),
            action = stringResource(R.string.today_quick_all),
            onAction = onSeeAll,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
            itemsIndexed(dishes, key = { _, quick -> quick.summary.dish.id }) { index, quick ->
                TiopRecipeCard(
                    recipe = RecipeDisplay(
                        title = quick.summary.dish.name,
                        photoUrl = quick.summary.dish.photoUrl,
                        meta = quickMeta(quick),
                    ),
                    onOpen = { onOpen(quick.summary.dish.id) },
                    modifier = Modifier.appear(index).width(RecipeCardWidth),
                )
            }
        }
    }
}

/**
 * Draws « À acheter près de toi »: the [dishes] of the nearest places and their price; « Carte » calls [onOpenMap].
 */
@Composable
internal fun NearbySection(dishes: List<NearbyDish>, onOpenMap: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        TiopSectionHeader(
            title = stringResource(R.string.today_nearby),
            action = stringResource(R.string.today_nearby_map),
            onAction = onOpenMap,
        )
        TiopCard {
            dishes.forEachIndexed { index, dish ->
                TiopIconRow(
                    icon = DesignR.drawable.ic_pin,
                    tone = TagTone.Blue,
                    title = dish.dishName,
                    subtitle = nearbySubtitle(dish),
                    onClick = onOpenMap,
                    value = priceText(dish.priceFcfa),
                    last = index == dishes.lastIndex,
                )
            }
        }
    }
}

/** Draws « Le savais-tu ? » with the [tip]; touching it calls [onOpen]. */
@Composable
internal fun TipSection(tip: NutritionTip, onOpen: () -> Unit) {
    TiopTipCard(
        label = stringResource(R.string.today_tip_title),
        text = stringResource(tipText(tip)),
        link = stringResource(R.string.today_tip_link, nutrientName(tip.nutrient)),
        onOpen = onOpen,
    )
}
