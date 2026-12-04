package com.aistra.hail.ui.apps

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp

@Immutable
internal data class AppIconStyle(
    val size: Dp?,
    val internalPadding: Dp?,
    val revision: Int = 0,
)
