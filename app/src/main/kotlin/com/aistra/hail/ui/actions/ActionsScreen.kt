package com.aistra.hail.ui.actions

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aistra.hail.R
import com.aistra.hail.app.AppInfo
import com.aistra.hail.ui.apps.AppIconStyle
import com.aistra.hail.ui.components.AppBar
import com.aistra.hail.ui.components.AppIcon
import com.aistra.hail.ui.icons.Add
import com.aistra.hail.utils.LaunchAction

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun ActionsScreen(
    ui: ActionsUiState,
    callbacks: ActionsCallbacks,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { AppBar(title = { Text(text = stringResource(R.string.title_actions)) }) },
        floatingActionButton = {
            MediumFloatingActionButton(onClick = { callbacks.onEdit(null) }) {
                Icon(
                    imageVector = Add,
                    contentDescription = stringResource(R.string.title_actions),
                    modifier = Modifier.size(FloatingActionButtonDefaults.MediumIconSize),
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
    ) { padding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding),
        ) {
            if (ui.actions.isEmpty()) {
                Text(
                    text = stringResource(R.string.nothing_here),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Center),
                )
            } else {
                ActionsList(
                    actions = ui.actions,
                    onExecute = callbacks.onExecute,
                    onLongClick = { ui.menuTarget = it },
                )
            }
            if (ui.editorTarget != null && ui.pickerTarget == null) {
                ActionEditorSheet(ui, callbacks, callbacks.onDiscardDraft)
            }
            ui.pickerTarget?.let { AppPickerSheet(ui) }
            ui.menuTarget?.let { ActionMenuSheet(ui, callbacks) }
            ui.deleteTarget?.let { DeleteActionSheet(ui, callbacks) }
        }
    }
}

@Composable
private fun ActionsList(
    actions: List<LaunchAction>,
    onExecute: (LaunchAction) -> Unit,
    onLongClick: (LaunchAction) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding =
            PaddingValues(
                start = dimensionResource(R.dimen.space200),
                end = dimensionResource(R.dimen.space200),
                top = dimensionResource(R.dimen.space100),
                bottom = 88.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        itemsIndexed(actions, key = { _, action -> action.id }) { index, action ->
            val info = remember(action.launchPackage) { AppInfo(action.launchPackage) }
            val appInfo = remember(action.launchPackage) { info.applicationInfo }
            val unfreezeNames = remember(action.unfreezePackages) { action.unfreezePackages.map { AppInfo(it).name } }
            SegmentedListItem(
                onClick = { onExecute(action) },
                onLongClick = { onLongClick(action) },
                onLongClickLabel = stringResource(R.string.action_edit_action),
                shapes = ListItemDefaults.segmentedShapes(index = index, count = actions.size),
                colors = segmentedColors(),
                verticalAlignment = Alignment.CenterVertically,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier.heightIn(min = dimensionResource(R.dimen.space900)).animateItem(placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec()),
                leadingContent = {
                    appInfo?.let {
                        AppIcon(
                            info = it,
                            dimmed = false,
                            style = AppIconStyle(size = 48.dp, internalPadding = 0.dp),
                            contentDescription = info.name,
                        )
                    }
                },
                content = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(0.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(text = info.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, modifier = Modifier.weight(1f).basicMarquee())
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = unfreezeNames.joinToString(", "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                modifier = Modifier.weight(1f).basicMarquee(),
                            )
                        }
                    }
                },
            )
        }
    }
}
