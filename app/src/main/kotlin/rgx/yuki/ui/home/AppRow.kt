package rgx.yuki.ui.home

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rgx.yuki.R
import rgx.yuki.YukiAppInfo
import rgx.yuki.YukiData
import rgx.yuki.ui.apps.AppIconStyle
import rgx.yuki.ui.components.AppIcon
import rgx.yuki.ui.components.AppIconFallback
import rgx.yuki.ui.components.AppTexts
import rgx.yuki.ui.components.AppTextsAppearance
import rgx.yuki.ui.components.AppTextsConfig
import rgx.yuki.ui.icons.MoreVert
import rgx.yuki.utils.AppMetaCache
import rgx.yuki.utils.Packages

/**
 * One app row in the segmented Home list (T7): 48dp leading app icon, headline via
 * [AppTexts] in Home configuration (BodyMedium, ellipsized), trailing more-vert
 * button. While [selectionMode] is active the row uses the selected overload (no checkbox).
 * State chip sourced from [YukiAppInfo.State] shown when not
 * uninstalled; the state is exposed to accessibility as the state description.
 */
@Composable
fun AppRow(
    appInfo: YukiAppInfo,
    callbacks: AppRowCallbacks,
    selected: Boolean,
    selectionMode: Boolean,
    shapes: ListItemShapes,
) {
    val packageName = appInfo.packageName
    val metadata = AppMetaCache.get(packageName)
    val state = metadata?.state ?: YukiAppInfo.State.UNKNOWN
    val disabled = state.isFrozen
    val uninstalled = state == YukiAppInfo.State.UNINSTALLED
    val grayscale = YukiData.grayscaleIcon
    val name = AppMetaCache.displayName(packageName)
    val stateLabel = stringResource(stateLabelRes(state))
    val cachedInfo = remember(packageName) { Packages.getApplicationInfoOrNull(packageName) }
    val androidInfoState =
        produceState<android.content.pm.ApplicationInfo?>(
            initialValue = cachedInfo,
            packageName,
        ) {
            if (value == null) {
                value = withContext(Dispatchers.IO) { Packages.getApplicationInfoOrNull(packageName) }
            }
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

private fun stateLabelRes(state: YukiAppInfo.State): Int =
    when (state) {
        YukiAppInfo.State.ENABLED -> R.string.state_enabled
        YukiAppInfo.State.DISABLED -> R.string.state_disabled
        YukiAppInfo.State.HIDDEN -> R.string.state_hidden
        YukiAppInfo.State.SUSPENDED -> R.string.state_suspended
        YukiAppInfo.State.STOPPED -> R.string.state_stopped
        YukiAppInfo.State.UNINSTALLED -> R.string.state_uninstalled
        YukiAppInfo.State.NOT_FOUND -> R.string.state_not_found
        YukiAppInfo.State.UNKNOWN -> R.string.state_unknown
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
 * Simple inline state chip showing [YukiAppInfo.State] as a labeled chip.
 * Uses Box + Text + background instead of Material3 Chip (not available in this project's
 * Compose version).
 */
@Composable
private fun HomeStateChip(state: YukiAppInfo.State) {
    val chipColor =
        when (state) {
            YukiAppInfo.State.ENABLED -> MaterialTheme.colorScheme.primaryContainer
            YukiAppInfo.State.DISABLED -> MaterialTheme.colorScheme.secondaryContainer
            else -> MaterialTheme.colorScheme.surface
        }
    val labelColor =
        when (state) {
            YukiAppInfo.State.ENABLED -> MaterialTheme.colorScheme.onPrimaryContainer
            YukiAppInfo.State.DISABLED -> MaterialTheme.colorScheme.onSecondaryContainer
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
