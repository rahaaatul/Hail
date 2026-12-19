package com.aistra.hail.ui.actions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aistra.hail.R
import com.aistra.hail.ui.components.BottomSheet
import com.aistra.hail.ui.components.SheetOptions
import com.aistra.hail.ui.components.animateHide
import com.aistra.hail.utils.LaunchAction
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ActionMenuSheet(
    ui: ActionsUiState,
    callbacks: ActionsCallbacks,
) {
    val target = ui.menuTarget ?: return
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
        )
    LaunchedEffect(Unit) { sheetState.show() }
    val scope = rememberCoroutineScope()
    BottomSheet(
        onDismissRequest = { ui.menuTarget = null },
        title = "Action",
        options = SheetOptions(containerColor = BottomSheetDefaults.ContainerColor, fillMaxHeight = false, sheetState = sheetState),
    ) {
        ActionMenuItems(ui, callbacks, target, sheetState, scope)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActionMenuItems(
    ui: ActionsUiState,
    callbacks: ActionsCallbacks,
    target: LaunchAction,
    sheetState: androidx.compose.material3.SheetState,
    scope: kotlinx.coroutines.CoroutineScope,
) {
    val entries =
        listOf(
            MenuEntry(EditFilledIcon, R.string.action_edit_action) { callbacks.onEdit(target) },
            MenuEntry(MobileArrowUpRightIcon, R.string.action_create_shortcut) { callbacks.onCreateShortcut(target) },
            MenuEntry(FileCopyIcon, R.string.action_duplicate) { callbacks.onDuplicate(target) },
            MenuEntry(DeleteForeverFilledIcon, R.string.action_delete) { ui.deleteTarget = target },
        )
    Column(
        modifier = Modifier.padding(start = dimensionResource(R.dimen.space300), top = 0.dp, end = dimensionResource(R.dimen.space300), bottom = dimensionResource(R.dimen.space300)),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        entries.forEachIndexed { index, entry ->
            MenuActionItem(
                index = index,
                icon = entry.icon,
                label = stringResource(entry.labelRes),
                onClick = {
                    scope.launch {
                        animateHide(sheetState) {
                            ui.menuTarget = null
                            entry.action()
                        }
                    }
                },
            )
        }
    }
}

private data class MenuEntry(
    val icon: ImageVector,
    val labelRes: Int,
    val action: () -> Unit,
)
