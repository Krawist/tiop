package com.tiop.feature.settings.health

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.NutritionRecord

// The only permission Tiop asks for: writing meals. It never asks to read.
private val WritePermissions = setOf(HealthPermission.getWritePermission(NutritionRecord::class))

/**
 * Remembers how to ask Health Connect for the permission to write meals. The returned function asks it and gives
 * [onResult] whether it is granted, or `null` when Health Connect is not available on the phone.
 */
@Composable
internal fun rememberHealthConnectRequest(onResult: (Boolean?) -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(PermissionController.createRequestPermissionResultContract()) {
        onResult(it.containsAll(WritePermissions))
    }
    return {
        if (healthConnectAvailable(context)) launcher.launch(WritePermissions) else onResult(null)
    }
}

/** Returns whether Health Connect is installed and up to date on the phone. */
private fun healthConnectAvailable(context: Context): Boolean =
    HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE
