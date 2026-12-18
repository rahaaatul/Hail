@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.aistra.hail.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aistra.hail.R
import com.aistra.hail.ui.icons.Add

/**
 * Home-screen FAB rendered in Compose.
 *
 * Mirrors the previous Views ExtendedFloatingActionButton behavior: shown on the Home
 * destination (hidden elsewhere), icon-only, extends/collapses with scroll direction, and
 * sits 16dp from the bottom and end edges (matching @dimen/fab_margin).
 */
@Composable
fun HomeFab(
    visible: Boolean,
    extended: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return
    ExtendedFloatingActionButton(
        onClick = onClick,
        expanded = extended,
        icon = { Icon(imageVector = Add, contentDescription = stringResource(R.string.title_apps)) },
        text = {},
        modifier =
            modifier
                .padding(16.dp),
    )
}
