@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.aistra.hail.ui.apps

import android.content.pm.ApplicationInfo
import androidx.annotation.StringRes
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aistra.hail.BuildConfig
import com.aistra.hail.R
import com.aistra.hail.app.AppManager
import com.aistra.hail.ui.components.AppIcon
import com.aistra.hail.ui.components.BottomSheet
import com.aistra.hail.ui.components.SheetOptions
import com.aistra.hail.ui.components.animateHide
import com.aistra.hail.utils.AppMetaCache
import kotlinx.coroutines.launch

@Composable
fun AppActionsSheet(
    info: ApplicationInfo,
    onDismissRequest: () -> Unit,
    onAction: (AppAction) -> Unit,
    onCopyText: (String) -> Unit,
    onExtractApk: () -> Unit,
) {
    val pkg = info.packageName
    val name = AppMetaCache.get(pkg)?.name ?: pkg
    val canForceStop =
        AppManager.supportsForceStop &&
            info.flags and ApplicationInfo.FLAG_INSTALLED != 0 &&
            pkg != BuildConfig.APPLICATION_ID
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
        )
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { runCatching { sheetState.show() } }

    fun dismiss() {
        scope.launch { animateHide(sheetState) { onDismissRequest() } }
    }
    BottomSheet(
        onDismissRequest = ::dismiss,
        title = name,
        options =
            SheetOptions(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                fillMaxHeight = false,
                sheetState = sheetState,
            ),
    ) {
        AppActionsHeader(
            info = info,
            name = name,
            pkg = pkg,
            onCopyText = onCopyText,
            onExtractApk = onExtractApk,
        )
        HorizontalDivider(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.space200), vertical = dimensionResource(R.dimen.space200)))
        AppActionsList(canForceStop = canForceStop, onAction = onAction, onDismiss = ::dismiss)
    }
}

@Composable
private fun AppActionsList(
    canForceStop: Boolean,
    onAction: (AppAction) -> Unit,
    onDismiss: () -> Unit,
) {
    val actions = AppActionItems.filter { it.action != AppAction.FORCE_STOP || canForceStop }
    Column(
        modifier =
            Modifier.padding(
                start = dimensionResource(R.dimen.space200),
                end = dimensionResource(R.dimen.space200),
                top = 0.dp,
                bottom = dimensionResource(R.dimen.space200),
            ),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        actions.forEachIndexed { i, item ->
            SegmentedListItem(
                onClick = {
                    onAction(item.action)
                    onDismiss()
                },
                shapes = ListItemDefaults.segmentedShapes(index = i, count = actions.size),
                colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                leadingContent = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                },
                content = { Text(text = stringResource(item.labelRes), style = MaterialTheme.typography.bodyLarge) },
            )
        }
    }
}

@Composable
private fun AppActionsHeader(
    info: ApplicationInfo,
    name: String,
    pkg: String,
    onCopyText: (String) -> Unit,
    onExtractApk: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    start = dimensionResource(R.dimen.space200),
                    end = dimensionResource(R.dimen.space200),
                    bottom = 0.dp,
                ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space150)),
    ) {
        AppIcon(
            info = info,
            dimmed = false,
            style = AppIconStyle(size = dimensionResource(R.dimen.space600), internalPadding = 0.dp),
            contentDescription = name,
            modifier =
                Modifier.combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = false),
                    onClick = {},
                    onLongClick = onExtractApk,
                ),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                modifier =
                    Modifier
                        .basicMarquee()
                        .pointerInput(Unit) { detectTapGestures(onLongPress = { onCopyText(name) }) },
            )
            Text(
                text = pkg,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier =
                    Modifier
                        .basicMarquee()
                        .pointerInput(Unit) { detectTapGestures(onLongPress = { onCopyText(pkg) }) },
            )
        }
    }
}

private data class AppActionItem(
    val action: AppAction,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
)

private val AppActionItems =
    listOf(
        AppActionItem(AppAction.DETAILS, R.string.action_details, Info),
        AppActionItem(AppAction.FORCE_STOP, R.string.action_force_stop, PowerSettingsNew),
        AppActionItem(AppAction.UNINSTALL, R.string.action_uninstall, Delete),
        AppActionItem(AppAction.REINSTALL, R.string.action_reinstall, Autorenew),
    )
