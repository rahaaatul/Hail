package com.aistra.hail.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.aistra.hail.R
import com.aistra.hail.app.AppInfo
import com.aistra.hail.app.HailData
import com.aistra.hail.ui.apps.AppIconStyle
import com.aistra.hail.ui.components.AppIcon
import com.aistra.hail.ui.components.AppIconFallback
import com.aistra.hail.ui.components.AppTexts
import com.aistra.hail.ui.components.AppTextsAppearance
import com.aistra.hail.ui.components.AppTextsConfig
import com.aistra.hail.ui.icons.MoreVert
import com.aistra.hail.utils.AppMetaCache
import com.aistra.hail.utils.HPackages
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * One app row in the segmented Home list (T7): 48dp leading app icon, headline via
 * [AppTexts] in Home configuration (BodyMedium, ellipsized), trailing more-vert
 * button. While [selectionMode] is active the row uses the selected overload (no checkbox).
 * State chip sourced from [AppInfo.State] shown when not
 * uninstalled; the state is exposed to accessibility as the state description.
 */
@Composable
fun AppRow(
    appInfo: AppInfo,
    callbacks: AppRowCallbacks,
    selected: Boolean,
    selectionMode: Boolean,
    shapes: ListItemShapes,
) {
    val packageName = appInfo.packageName
    val metadata = AppMetaCache.get(packageName)
    val state = metadata?.state ?: AppInfo.State.UNKNOWN
    val disabled = state.isFrozen
    val uninstalled = state == AppInfo.State.UNINSTALLED
    val grayscale = HailData.grayscaleIcon
    val name = AppMetaCache.displayName(packageName)
    val stateLabel = stringResource(stateLabelRes(state))
    val androidInfoState =
        produceState<android.content.pm.ApplicationInfo?>(
            initialValue = null,
            packageName,
        ) {
            value = withContext(Dispatchers.IO) { HPackages.getApplicationInfoOrNull(packageName) }
        }
    val androidInfo = androidInfoState.value
    val colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    val rowModifier = Modifier.semantics { stateDescription = stateLabel }
    val supporting: (@Composable () -> Unit)? =
        if (!uninstalled) {
            { HomeStateChip(state = state) }
        } else {
            null
        }

    if (selectionMode) {
        SegmentedListItem(
            selected = selected,
            onClick = callbacks.onClick,
            onLongClick = callbacks.onLongClick,
            shapes = shapes,
            modifier = rowModifier,
            colors = colors,
            verticalAlignment = Alignment.CenterVertically,
            leadingContent = { AppRowLeading(androidInfo, grayscale, disabled, name) },
            supportingContent = supporting,
        ) {
            AppRowText(name, disabled, uninstalled, grayscale, Modifier.padding(bottom = 6.dp))
        }
    } else {
        SegmentedListItem(
            onClick = callbacks.onClick,
            onLongClick = callbacks.onLongClick,
            shapes = shapes,
            modifier = rowModifier,
            colors = colors,
            verticalAlignment = Alignment.CenterVertically,
            leadingContent = { AppRowLeading(androidInfo, grayscale, disabled, name) },
            supportingContent = supporting,
            trailingContent = { AppRowTrailing(callbacks.onTrailingClick) },
        ) {
            AppRowText(name, disabled, uninstalled, grayscale, Modifier.padding(bottom = 6.dp))
        }
    }
}

@Composable
private fun AppRowText(
    name: String,
    disabled: Boolean,
    uninstalled: Boolean,
    grayscale: Boolean,
    modifier: Modifier = Modifier,
) {
    AppTexts(
        modifier = modifier,
        name = name,
        appearance = AppTextsAppearance(disabled = disabled, uninstalled = uninstalled, grayscale = grayscale),
        config = AppTextsConfig(style = MaterialTheme.typography.bodyMedium, marquee = false),
    )
}

private fun stateLabelRes(state: AppInfo.State): Int =
    when (state) {
        AppInfo.State.ENABLED -> R.string.state_enabled
        AppInfo.State.DISABLED -> R.string.state_disabled
        AppInfo.State.HIDDEN -> R.string.state_hidden
        AppInfo.State.SUSPENDED -> R.string.state_suspended
        AppInfo.State.STOPPED -> R.string.state_stopped
        AppInfo.State.UNINSTALLED -> R.string.state_uninstalled
        AppInfo.State.NOT_FOUND -> R.string.state_not_found
        AppInfo.State.UNKNOWN -> R.string.state_unknown
    }

@Composable
private fun AppRowLeading(
    androidInfo: android.content.pm.ApplicationInfo?,
    grayscale: Boolean,
    disabled: Boolean,
    name: String,
) {
    if (androidInfo != null) {
        AppIcon(
            info = androidInfo,
            dimmed = grayscale && disabled,
            style = AppIconStyle(size = 48.dp, internalPadding = 0.dp, revision = 0),
            contentDescription = name,
        )
    } else {
        AppIconFallback(contentDescription = name, modifier = Modifier.size(48.dp))
    }
}

@Composable
private fun AppRowTrailing(onTrailingClick: () -> Unit) {
    IconButton(onClick = onTrailingClick) {
        Icon(
            imageVector = MoreVert,
            contentDescription = stringResource(R.string.action_more_options),
        )
    }
}

/**
 * Simple inline state chip showing [AppInfo.State] as a labeled chip.
 * Uses Box + Text + background instead of Material3 Chip (not available in this project's
 * Compose version).
 */
@Composable
private fun HomeStateChip(state: AppInfo.State) {
    val chipColor =
        when (state) {
            AppInfo.State.ENABLED -> MaterialTheme.colorScheme.primaryContainer
            AppInfo.State.DISABLED -> MaterialTheme.colorScheme.secondaryContainer
            AppInfo.State.UNINSTALLED -> MaterialTheme.colorScheme.errorContainer
            else -> MaterialTheme.colorScheme.surface
        }
    val labelColor =
        when (state) {
            AppInfo.State.ENABLED -> MaterialTheme.colorScheme.onPrimaryContainer
            AppInfo.State.DISABLED -> MaterialTheme.colorScheme.onSecondaryContainer
            AppInfo.State.UNINSTALLED -> MaterialTheme.colorScheme.onErrorContainer
            else -> MaterialTheme.colorScheme.onSurface
        }

    androidx.compose.foundation.layout.Row(
        modifier =
            Modifier
                .background(color = chipColor, shape = RoundedCornerShape(4.dp)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(stateLabelRes(state)),
            style = MaterialTheme.typography.labelSmall,
            color = labelColor,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
        )
    }
}
