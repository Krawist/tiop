package com.tiop.feature.settings.health

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import com.tiop.core.data.health.HealthPermissions

/**
 * Remembers how to ask Health Connect for the permissions of the link: writing meals, and reading the sessions, the
 * active calories, the steps and the weight, each one refusable. The returned function asks them and gives
 * [onResult] whether writing meals is granted, which the link needs, or `null` when Health Connect is not available.
 */
@Composable
internal fun rememberHealthConnectRequest(onResult: (Boolean?) -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(PermissionController.createRequestPermissionResultContract()) {
        onResult(HealthPermissions.write in it)
    }
    return {
        if (healthConnectAvailable(context)) launcher.launch(HealthPermissions.all) else onResult(null)
    }
}

/** Returns whether Health Connect is installed and up to date on the phone. */
private fun healthConnectAvailable(context: Context): Boolean =
    HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE
