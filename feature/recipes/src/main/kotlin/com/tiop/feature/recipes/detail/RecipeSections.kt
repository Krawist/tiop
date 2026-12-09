package com.tiop.feature.recipes.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import com.tiop.core.design.R as DesignR
import com.tiop.core.design.component.ActionTile
import com.tiop.core.design.component.GalleryItem
import com.tiop.core.design.component.TiopActionTiles
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopFilterChip
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopMediaGallery
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.component.TiopSectionLabel
import com.tiop.core.design.component.TiopStepper
import com.tiop.core.design.component.TiopTextLink
import com.tiop.core.design.nutrition.TiopNutritionSummary
import com.tiop.core.design.nutrition.nutrientFigure
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.nutrition.PortionNutrition
import com.tiop.feature.recipes.R
import com.tiop.feature.recipes.adapt.AdaptWishes
import com.tiop.feature.recipes.sourceName

/**
 * Draws the video and the photo of the dish to swipe, how to see them, and who took the photo with its licence, or the
 * source it comes from.
 */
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
        val hint = stringResource(R.string.recipe_swipe_hint).takeIf { video != null && detail.photoUrl != null }
        val credit = detail.photoCredit
        val source = detail.origin?.source
        val creditText = when {
            detail.photoUrl == null -> null
            credit != null -> stringResource(R.string.recipe_photo_credit_by, credit.author, credit.licence)
            source != null -> stringResource(R.string.recipe_photo_credit, sourceName(source))
            else -> null
        }
        listOfNotNull(hint, creditText).takeIf { it.isNotEmpty() }?.let { parts ->
            Text(text = parts.joinToString(" · "), style = TiopTheme.type.caption, color = TiopTheme.inkMuted)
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

/**
 * Draws what one portion of the user brings to their day: energy, protein, carbohydrates and fat, which the [actions]
 * open in full, with a hint when one portion is not enough energy for the day, and a link to the profile when the
 * needs are an estimate.
 */
@Composable
internal fun RecipeNutrition(nutrition: PortionNutrition, actions: RecipeActions) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        TiopSectionLabel(text = stringResource(R.string.recipe_for_your_day))
        TiopNutritionSummary(
            energy = nutrientFigure(Nutrient.Energy, nutrition),
            protein = nutrientFigure(Nutrient.Protein, nutrition),
            carbohydrates = nutrientFigure(Nutrient.Carbohydrates, nutrition),
            fat = nutrientFigure(Nutrient.Fat, nutrition),
            onClick = actions.onOpenNutrition,
        )
        // A partial profile gives the needs of a reference adult: the user is asked to complete it.
        if (nutrition.estimated) {
            TiopTextLink(
                text = stringResource(R.string.recipe_estimated),
                alone = false,
                onClick = actions.onOpenProfile,
            )
        }
        if (nutrition.statuses[Nutrient.Energy] == NutrientStatus.NotEnough) {
            Text(
                text = stringResource(R.string.recipe_portion_not_enough),
                style = TiopTheme.type.caption,
                color = TiopTheme.inkMuted,
            )
        }
    }
}

/** Draws the ingredients for the people chosen, with the stepper that changes how many they are. */
@Composable
internal fun RecipeIngredients(detail: RecipeDetail, onFewerPeople: (() -> Unit)?, onMorePeople: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TiopSectionLabel(text = stringResource(R.string.recipe_ingredients))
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

/**
 * Draws « Adapter avec l'IA » and its chips: each gives its wish to [onAdapt], and « Autre chose… » opens the sheet to
 * type or say one.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RecipeAdapt(onAdapt: (String?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        TiopSectionLabel(text = stringResource(R.string.adapt_title))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
            verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
        ) {
            AdaptWishes.forEach { wish ->
                val text = stringResource(wish)
                TiopFilterChip(label = text, selected = false, onClick = { onAdapt(text) })
            }
            TiopFilterChip(label = stringResource(R.string.adapt_other), selected = false, onClick = { onAdapt(null) })
        }
    }
}

/** Draws who wrote the recipe of [detail] and under which licence. */
@Composable
internal fun RecipeCredit(detail: RecipeDetail) {
    detail.origin?.let { origin ->
        Text(
            text = origin.licence?.let { stringResource(R.string.recipe_credit_licence, origin.attribution, it) }
                ?: stringResource(R.string.recipe_credit, origin.attribution),
            style = TiopTheme.type.caption,
            color = TiopTheme.inkMuted,
        )
    }
}

/**
 * Draws the tiles at the end of the recipe of [detail]: Source when the recipe has a page of its own, Collection
 * naming the [collection] that holds it (or « Aucune »), and Partager.
 */
@Composable
internal fun RecipeTiles(detail: RecipeDetail, actions: RecipeActions, collection: String?) {
    val uriHandler = LocalUriHandler.current
    // A recipe written for Tiop has no page of its own.
    val source = detail.origin?.takeIf { it.url.isNotBlank() }?.let { origin ->
        ActionTile(
            icon = DesignR.drawable.ic_open_link,
            label = stringResource(R.string.recipe_tile_source),
            detail = sourceName(origin.source),
            onClick = { uriHandler.openUri(origin.url) },
        )
    }
    TiopActionTiles(
        tiles = listOfNotNull(
            source,
            ActionTile(
                icon = DesignR.drawable.ic_bookmark,
                label = stringResource(R.string.recipe_tile_collection),
                detail = collection ?: stringResource(R.string.recipe_tile_no_collection),
                onClick = actions.onCollect,
            ),
            ActionTile(
                icon = DesignR.drawable.ic_share,
                label = stringResource(R.string.recipe_tile_share),
                detail = stringResource(R.string.recipe_tile_share_detail),
                onClick = actions.onShare,
            ),
        ),
    )
}

/**
 * Says the recipe was found on the internet, or [adapted] by the model, with « Garder la recette », which [onKeep] adds
 * to the user's recipes.
 */
@Composable
internal fun DiscoveredNotice(adapted: Boolean, onKeep: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        Text(
            text = stringResource(if (adapted) R.string.recipe_adapted else R.string.recipe_discovered),
            style = TiopTheme.type.bodySmall,
            color = TiopTheme.inkMuted,
        )
        TiopSecondaryButton(text = stringResource(R.string.recipe_keep), onClick = onKeep)
    }
}
