package com.tiop.core.design.permission

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Returns what asks for the camera when it is not allowed yet, then gives [then] whether it is allowed; already
 * allowed, it calls [then] at once.
 */
@Composable
fun rememberCameraRequest(then: (Boolean) -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission(), then)
    return {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            then(true)
        } else {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }
}
