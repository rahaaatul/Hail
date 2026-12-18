package com.aistra.hail.ui.home

import androidx.compose.ui.graphics.vector.ImageVector

/** One icon shortcut in a Home sheet's horizontal shortcut row (T8). */
data class SheetShortcut(
    val icon: ImageVector,
    val labelRes: Int,
    val onClick: () -> Unit,
)
