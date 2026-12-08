package com.tiop.feature.settings.exclusions

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.Preparation
import com.tiop.feature.settings.R

/** Returns the foods kept out, such as « Piment, oignon cru », at most [SUMMARY_FOODS] then « … », or « Aucun ». */
@Composable
internal fun exclusionsSummary(exclusions: List<Exclusion>): String {
    val foods = exclusions.distinctBy { it.group to it.preparation }.map {
        if (it.preparation == Preparation.Raw) stringResource(R.string.exclusions_raw_name, it.group) else it.group
    }
    return when {
        foods.isEmpty() -> stringResource(R.string.settings_exclusions_none)
        foods.size > SUMMARY_FOODS -> foods.take(SUMMARY_FOODS).joinToString(", ") + "…"
        else -> foods.joinToString(", ")
    }
}

// Réglages names the first two foods kept out; the page lists them all.
private const val SUMMARY_FOODS = 2
