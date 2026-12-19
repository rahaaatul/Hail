package com.aistra.hail.ui.settings

import android.content.Context
import androidx.activity.result.ActivityResultLauncher
import kotlinx.coroutines.CoroutineScope

internal data class WorkingModeContext(
    val context: Context,
    val scope: CoroutineScope,
    val requestPermissionLauncher: ActivityResultLauncher<String>,
    val onShowDeviceOwnerDialog: () -> Unit,
)
