package com.aistra.hail.ui.actions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aistra.hail.R
import com.aistra.hail.app.AppInfo
import com.aistra.hail.ui.apps.AppIcon
import com.aistra.hail.ui.apps.AppIconStyle
import com.aistra.hail.ui.components.HailBottomSheet
import com.aistra.hail.ui.components.SheetOptions
import com.aistra.hail.ui.components.animateHide
import com.aistra.hail.utils.LaunchAction
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun DeleteActionSheet(
    ui: ActionsUiState,
    callbacks: ActionsCallbacks,
) {
    val target = ui.deleteTarget ?: return
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
        )
    LaunchedEffect(Unit) { sheetState.show() }
    val scope = rememberCoroutineScope()
    HailBottomSheet(
        onDismissRequest = { ui.deleteTarget = null },
        options =
            SheetOptions(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                fillMaxHeight = false,
                sheetState = sheetState,
            ),
    ) {
        Column(
            modifier =
                Modifier.padding(
                    start = dimensionResource(R.dimen.space300),
                    top = 0.dp,
                    end = dimensionResource(R.dimen.space300),
                    bottom = dimensionResource(R.dimen.space300),
                ),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.action_remove_title), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                Row {
                    FilledIconButton(
                        onClick = {
                            scope.launch {
                                animateHide(sheetState) {
                                    ui.deleteTarget = null
                                    callbacks.onDelete(target)
                                }
                            }
                        },
                        modifier = Modifier.size(dimensionResource(R.dimen.space400)),
                        shapes = IconButtonDefaults.shapes(),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError),
                    ) { Icon(DeleteIcon, contentDescription = stringResource(R.string.action_delete), modifier = Modifier.size(dimensionResource(R.dimen.space300))) }
                }
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.space100)))
            DeleteActionItems(target)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DeleteActionItems(target: LaunchAction) {
    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        SegmentedListItem(
            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 2),
            colors = segmentedColors(),
            contentPadding = segmentedPadding(),
            content = {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space100)),
                    verticalArrangement = Arrangement.Center,
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.action_delete_prerequisites), style = MaterialTheme.typography.bodyLarge)
                    // Validation (editorDraftValid) requires a non-empty unfreeze list, so prerequisites are never empty here.
                    target.unfreezePackages.forEach { pkg ->
                        DeleteActionAppIcon(pkg)
                    }
                }
            },
        )
        SegmentedListItem(
            shapes = ListItemDefaults.segmentedShapes(index = 1, count = 2),
            colors = segmentedColors(),
            contentPadding = segmentedPadding(),
            content = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space100))) {
                    Text(stringResource(R.string.action_delete_main), style = MaterialTheme.typography.bodyLarge)
                    DeleteActionAppIcon(target.launchPackage)
                }
            },
        )
    }
}

@Composable
private fun DeleteActionAppIcon(pkg: String) {
    val appInfo = remember(pkg) { AppInfo(pkg) }
    val applicationInfo = remember(pkg) { appInfo.applicationInfo }
    if (applicationInfo != null) {
        AppIcon(
            info = applicationInfo,
            dimmed = false,
            style = AppIconStyle(size = dimensionResource(R.dimen.space300), internalPadding = 0.dp),
            contentDescription = appInfo.name,
        )
    } else {
        Icon(
            imageVector = Icons.Outlined.Android,
            contentDescription = appInfo.name,
            modifier = Modifier.size(dimensionResource(R.dimen.space300)),
        )
    }
}
