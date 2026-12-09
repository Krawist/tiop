package com.tiop.feature.history.logmeal

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.TiopTextLink
import com.tiop.core.design.mascot.LoaderKind
import com.tiop.core.design.mascot.TiopLoader
import com.tiop.core.design.permission.rememberCameraRequest
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.feature.history.R
import java.io.ByteArrayOutputStream

// A photo good enough to tell a dish, light enough to send.
private const val JPEG_QUALITY = 85

/**
 * Draws « Prendre une photo du plat », which asks for the camera, takes the photo and gives it to [onPhoto] as a
 * JPEG; while Tiop looks at it ([recognizing]), the mascot at work instead.
 */
@Composable
internal fun PlatePhotoLink(recognizing: Boolean, taken: Boolean, onPhoto: (ByteArray) -> Unit) {
    val take = rememberPlatePhoto(onPhoto)
    if (recognizing) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TiopLoader(kind = LoaderKind.Recognizing)
            Text(
                text = stringResource(R.string.log_meal_recognizing),
                style = TiopTheme.type.body,
                color = TiopTheme.palette.ink,
            )
        }
    } else {
        TiopTextLink(
            text = stringResource(if (taken) R.string.log_meal_photo_again else R.string.log_meal_photo),
            onClick = take,
        )
    }
}

/**
 * Returns what takes the photo of a plate: it asks for the camera, then gives the photo to [onPhoto] as a JPEG; nothing
 * happens when the camera is refused or the photo cancelled.
 */
@Composable
internal fun rememberPlatePhoto(onPhoto: (ByteArray) -> Unit): () -> Unit {
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        bitmap?.let {
            val bytes = ByteArrayOutputStream()
            it.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, bytes)
            onPhoto(bytes.toByteArray())
        }
    }
    return rememberCameraRequest { allowed -> if (allowed) camera.launch(null) }
}
