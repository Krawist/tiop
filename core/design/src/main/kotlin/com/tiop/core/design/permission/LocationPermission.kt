package com.tiop.core.design.permission

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable

/**
 * Returns what asks for the position while Tiop is open (precise or rough, as the user picks), then calls [then]
 * whatever the answer: refused, Tiop works the same, without the position. Android does not ask again once allowed.
 */
@Composable
fun rememberLocationRequest(then: () -> Unit): () -> Unit {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { then() }
    return {
        launcher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }
}
