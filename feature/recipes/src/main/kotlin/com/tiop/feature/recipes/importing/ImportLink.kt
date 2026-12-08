package com.tiop.feature.recipes.importing

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.TiopBottomSheet
import com.tiop.core.design.component.TiopSaveField
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.component.TiopTextLink
import com.tiop.feature.recipes.R

private val WebLink = Regex("""https?://\S+""")

/**
 * Draws « Importer une recette », which opens a sheet: a link to paste, or the photo of a printed recipe to choose;
 * [onImport] receives what the user gave.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ImportLink(onImport: (ImportRequest) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    var link by rememberSaveable { mutableStateOf<String?>(null) }
    val photo = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let {
            open = false
            onImport(ImportRequest(link = null, imageUri = it.toString()))
        }
    }
    TiopTextLink(text = stringResource(R.string.recipes_import), onClick = { open = true })
    if (open) {
        val notALink = stringResource(R.string.import_not_link)
        TiopBottomSheet(title = stringResource(R.string.import_title), onDismiss = { open = false }) {
            TiopSaveField(
                label = stringResource(R.string.import_link),
                initial = "",
                onSave = { text ->
                    link = WebLink.find(text)?.value
                    notALink.takeIf { link == null }
                },
                onSaved = {
                    open = false
                    link?.let { onImport(ImportRequest(link = it, imageUri = null)) }
                },
                placeholder = stringResource(R.string.import_link_placeholder),
            )
            TiopSecondaryButton(
                text = stringResource(R.string.import_choose_photo),
                onClick = { photo.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            )
        }
    }
}
