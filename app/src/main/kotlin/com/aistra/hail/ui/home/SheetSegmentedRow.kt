package com.aistra.hail.ui.home

import androidx.compose.ui.graphics.vector.ImageVector

/**
 * One row in a Home sheet's segmented list (T8). Non-null [expanded] marks an
 * expandable parent row (chevron shown); child rows are simply following entries
 * included by the caller when expanded.
 */
data class SheetSegmentedRow(
    val icon: ImageVector,
    val labelRes: Int,
    val onClick: () -> Unit,
    val expanded: Boolean? = null,
)
