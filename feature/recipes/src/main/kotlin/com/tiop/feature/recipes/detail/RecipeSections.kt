package com.tiop.feature.recipes.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.tiop.core.design.component.GalleryItem
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopMediaGallery
import com.tiop.core.design.component.TiopStepper
import com.tiop.core.design.component.TiopTextLink
import com.tiop.core.design.nutrition.NutrientFigure
import com.tiop.core.design.nutrition.TiopNutritionSummary
import com.tiop.core.design.nutrition.nutrientName
import com.tiop.core.design.nutrition.unitOf
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Nutrient
import com.tiop.feature.recipes.R
import com.tiop.feature.recipes.sourceName

/** Draws the video and the photo of the dish, with where the photo comes from. */
@Composable
internal fun RecipeMedia(detail: RecipeDetail) {
    val uriHandler = LocalUriHandler.current
    val video = detail.videoUrl
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        TiopMediaGallery(
            items = listOfNotNull(
                video?.let { GalleryItem(photoUrl = detail.photoUrl, video = true) },
                GalleryItem(photoUrl = detail.photoUrl, video = false),
            ),
            videoLabel = stringResource(R.string.recipe_video),
            onPlayVideo = { video?.let(uriHandler::openUri) },
        )
        detail.origin?.takeIf { detail.photoUrl != null }?.let { origin ->
            Text(
                text = stringResource(R.string.recipe_photo_credit, sourceName(origin.source)),
                style = TiopTheme.type.caption,
                color = TiopTheme.inkMuted,
            )
        }
    }
}

/** Draws the name of the dish and the line under it: its time, the foods it leaves out and how long it keeps. */
@Composable
internal fun RecipeHeader(detail: RecipeDetail) {
    val keeps = if (detail.keepsDays > 0) {
        pluralStringResource(R.plurals.recipe_keeps_days, detail.keepsDays, detail.keepsDays)
    } else {
        stringResource(R.string.recipe_keeps_same_day)
    }
    val parts = listOfNotNull(detail.minutes?.let { stringResource(R.string.recipes_minutes, it) }) +
        detail.kept.map { stringResource(R.string.recipe_without, it.lowercase()) } +
        keeps
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space1)) {
        Text(
            text = detail.name,
            style = TiopTheme.type.title,
            color = TiopTheme.palette.ink,
            modifier = Modifier.semantics { heading() },
        )
        Text(text = parts.joinToString(" · "), style = TiopTheme.type.bodySmall, color = TiopTheme.inkMuted)
    }
}

/** Draws what one portion of the user brings to their day: energy, protein, carbohydrates and fat. */
@Composable
internal fun RecipeNutrition(nutrition: PortionNutrition) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        SectionLabel(text = stringResource(R.string.recipe_for_your_day))
        // The detail of every nutrient is the dish nutrition page, which comes with its own ticket.
        TiopNutritionSummary(
            energy = figureOf(Nutrient.Energy, nutrition),
            protein = figureOf(Nutrient.Protein, nutrition),
            carbohydrates = figureOf(Nutrient.Carbohydrates, nutrition),
            fat = figureOf(Nutrient.Fat, nutrition),
            onClick = {},
        )
    }
}

/** Returns the figure of [nutrient] in the [nutrition] of a portion. */
@Composable
private fun figureOf(nutrient: Nutrient, nutrition: PortionNutrition) = NutrientFigure(
    name = nutrientName(nutrient),
    amount = nutrition.amounts[nutrient],
    unit = unitOf(nutrient),
    zone = nutrition.zones[nutrient],
    status = nutrition.statuses[nutrient],
)

/** Draws the ingredients for the people chosen, with the stepper that changes how many they are. */
@Composable
internal fun RecipeIngredients(detail: RecipeDetail, onFewerPeople: (() -> Unit)?, onMorePeople: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionLabel(text = stringResource(R.string.recipe_ingredients))
            TiopStepper(
                label = stringResource(R.string.recipe_for_people, detail.people),
                onDecrease = onFewerPeople,
                onIncrease = onMorePeople,
                descriptions =
                stringResource(R.string.recipe_fewer_people) to stringResource(R.string.recipe_more_people),
            )
        }
        TiopCard {
            detail.lines.forEachIndexed { index, line ->
                TiopListRow(label = line.name, value = line.amount, last = index == detail.lines.lastIndex)
            }
        }
    }
}

/** Draws where the recipe comes from, with its licence and a link to its page. */
@Composable
internal fun RecipeSource(detail: RecipeDetail) {
    val uriHandler = LocalUriHandler.current
    detail.origin?.let { origin ->
        Column {
            Text(
                text = origin.licence?.let { stringResource(R.string.recipe_credit_licence, origin.attribution, it) }
                    ?: stringResource(R.string.recipe_credit, origin.attribution),
                style = TiopTheme.type.caption,
                color = TiopTheme.inkMuted,
            )
            TiopTextLink(text = stringResource(R.string.recipe_source), onClick = { uriHandler.openUri(origin.url) })
        }
    }
}

/** Draws the small title of a part of the page, such as « Ingrédients ». */
@Composable
internal fun SectionLabel(text: String) {
    Text(
        text = text,
        style = TiopTheme.type.label,
        color = TiopTheme.inkMuted,
        modifier = Modifier.semantics { heading() },
    )
}
