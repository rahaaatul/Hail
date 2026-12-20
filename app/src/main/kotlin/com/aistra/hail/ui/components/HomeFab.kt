@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.aistra.hail.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MediumFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aistra.hail.R
import com.aistra.hail.ui.icons.Add

/**
 * Home-screen FAB rendered in Compose.
 *
 * Uses the expressive medium FAB, the recommended size in Material 3 Expressive. It is shown
 * only on the Home destination and sits 16dp from the bottom and end edges (matching
 * @dimen/fab_margin).
 */
@Composable
fun HomeFab(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return
    MediumFloatingActionButton(
        onClick = onClick,
        modifier = modifier.padding(16.dp),
    ) {
        Icon(
            imageVector = Add,
            contentDescription = stringResource(R.string.action_add_apps),
            modifier = Modifier.size(FloatingActionButtonDefaults.MediumIconSize),
        )
    }
}
