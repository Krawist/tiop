package com.tiop

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import com.tiop.core.design.R as DesignR
import com.tiop.core.design.component.ActionTile
import com.tiop.core.design.component.TiopQuickAddSheet
import com.tiop.feature.history.navigateToLogMeal
import com.tiop.feature.history.navigateToPlatePhoto
import com.tiop.feature.places.add.AddPlaceSheet
import com.tiop.feature.places.navigateToPlace
import com.tiop.feature.recipes.importing.ImportRecipeSheet
import com.tiop.feature.recipes.navigateToImport
import com.tiop.feature.recipes.navigateToPantry

/**
 * Draws the [sheet] of the « + »: « Ajouter », then « Importer une recette » or « Ajouter un lieu » when chosen there.
 * [onSheet] changes the sheet shown; each action opens its screen through [navController].
 */
@Composable
internal fun QuickAddSheets(sheet: AddSheet, onSheet: (AddSheet) -> Unit, navController: NavHostController) {
    val close = { onSheet(AddSheet.None) }
    when (sheet) {
        AddSheet.None -> Unit
        AddSheet.Menu -> TiopQuickAddSheet(
            title = stringResource(R.string.add_title),
            main = ActionTile(
                icon = DesignR.drawable.ic_plus,
                label = stringResource(R.string.add_meal),
                detail = stringResource(R.string.add_meal_detail),
                onClick = { navController.navigateToLogMeal() },
            ),
            tiles = listOf(
                ActionTile(
                    icon = DesignR.drawable.ic_camera,
                    label = stringResource(R.string.add_photo),
                    detail = stringResource(R.string.add_photo_detail),
                    onClick = { navController.navigateToPlatePhoto() },
                ),
                ActionTile(
                    icon = DesignR.drawable.ic_fridge,
                    label = stringResource(R.string.add_fridge),
                    detail = stringResource(R.string.add_fridge_detail),
                    onClick = { navController.navigateToPantry() },
                ),
                ActionTile(
                    icon = DesignR.drawable.ic_link,
                    label = stringResource(R.string.add_recipe),
                    detail = stringResource(R.string.add_recipe_detail),
                    onClick = { onSheet(AddSheet.Recipe) },
                ),
                ActionTile(
                    icon = DesignR.drawable.ic_tab_places,
                    label = stringResource(R.string.add_place),
                    detail = stringResource(R.string.add_place_detail),
                    onClick = { onSheet(AddSheet.Place) },
                ),
            ),
            onDismiss = close,
        )
        AddSheet.Recipe -> ImportRecipeSheet(onImport = { navController.navigateToImport(it) }, onDismiss = close)
        AddSheet.Place -> AddPlaceSheet(onAdded = { navController.navigateToPlace(it) }, onDismiss = close)
    }
}
