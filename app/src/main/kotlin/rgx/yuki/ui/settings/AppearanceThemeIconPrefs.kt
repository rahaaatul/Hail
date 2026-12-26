package rgx.yuki.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import rgx.yuki.R
import rgx.yuki.ui.RowTokens
import rgx.yuki.ui.components.BottomSheet
import rgx.yuki.ui.components.SheetOptions
import rgx.yuki.ui.components.animateHide
import rgx.yuki.ui.icons.DarkMode
import rgx.yuki.ui.icons.DashboardCustomize
import rgx.yuki.ui.icons.FilterBAndW
import rgx.yuki.ui.icons.HighDensity
import rgx.yuki.ui.icons.Layers
import rgx.yuki.ui.icons.PlayingCards
import rgx.yuki.ui.icons.Speed
import rgx.yuki.ui.icons.TextFields
import rgx.yuki.ui.navigation.FontsKey
import rgx.yuki.ui.navigation.Navigator
import rgx.yuki.ui.navigation.ThemeKey

fun androidx.compose.foundation.lazy.LazyListScope.appearanceThemePreferences(
    prefs: AppearancePrefs,
    darkTheme: Boolean,
    navigator: Navigator?,
) {
    item(key = R.string.theme, contentType = "SettingsRow") {
        SettingsRow(
            row =
                SettingsRowModel(
                    id = "theme",
                    title = R.string.theme,
                    icon = DarkMode,
                    iconColor = SettingsTileColor.PURPLE,
                ),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.START,
            onClick = { navigator?.navigate(ThemeKey) },
        )
    }
    item(key = R.string.title_fonts, contentType = "SettingsRow") {
        SettingsRow(
            row =
                SettingsRowModel(
                    id = "fonts",
                    title = R.string.title_fonts,
                    icon = TextFields,
                    iconColor = SettingsTileColor.BLUE,
                ),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.CENTER,
            onClick = { navigator?.navigate(FontsKey) },
        )
    }
    item(key = R.string.animation_speed, contentType = "SettingsRow") {
        AnimationSpeedRow(prefs = prefs, darkTheme = darkTheme)
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun AnimationSpeedSheet(
    prefs: AppearancePrefs,
    sheetState: androidx.compose.material3.SheetState,
    showSheet: androidx.compose.runtime.MutableState<Boolean>,
) {
    val labels = listOf("None", "Slow", "Normal", "Fast")
    val safeIndex = prefs.animationSpeed.value.coerceIn(0, labels.lastIndex)
    BottomSheet(
        onDismissRequest = { showSheet.value = false },
        title = stringResource(R.string.animation_speed),
        options =
            SheetOptions(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                fillMaxHeight = false,
                sheetState = sheetState,
            ),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            labels.forEachIndexed { i, label ->
                SegmentedListItem(
                    selected = i == safeIndex,
                    onClick = {
                        prefs.animationSpeed.value = i
                    },
                    shapes = segmentedStaticShapes(index = i, count = labels.size),
                    colors =
                        ListItemDefaults.segmentedColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            selectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            selectedContentColor = MaterialTheme.colorScheme.onSurface,
                            selectedTrailingContentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    contentPadding = ListItemDefaults.ContentPadding,
                    trailingContent = { RadioButton(selected = i == safeIndex, onClick = null) },
                    content = { Text(label) },
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun AnimationSpeedRow(
    prefs: AppearancePrefs,
    darkTheme: Boolean,
) {
    val labels = listOf("None", "Slow", "Normal", "Fast")
    val safeIndex = prefs.animationSpeed.value.coerceIn(0, labels.lastIndex)
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
        )
    val showSheet = remember { mutableStateOf(false) }
    SettingsRow(
        row =
            SettingsRowModel(
                id = "animation_speed",
                title = R.string.animation_speed,
                icon = Speed,
                iconColor = SettingsTileColor.PURPLE,
            ),
        darkTheme = darkTheme,
        shapeState = SettingsShapeState.END,
        onClick = { showSheet.value = true },
        trailing = { Text(text = labels[safeIndex], style = MaterialTheme.typography.labelLarge) },
    )
    if (showSheet.value) {
        AnimationSpeedSheet(
            prefs = prefs,
            sheetState = sheetState,
            showSheet = showSheet,
        )
    }
}

fun androidx.compose.foundation.lazy.LazyListScope.appearanceIconPreferences(
    prefs: AppearancePrefs,
    darkTheme: Boolean,
    iconPackNames: Map<String, String>,
    showIconPackDialog: MutableState<Boolean>,
) {
    item(key = "gap_icon", contentType = "Spacer") {
        Spacer(modifier = Modifier.height(RowTokens.BetweenGroupsGap))
    }
    appearanceIconPackRow(
        prefs = prefs,
        darkTheme = darkTheme,
        iconPackNames = iconPackNames,
        showIconPackDialog = showIconPackDialog,
    )
    appearanceCompactIconRow(prefs = prefs, darkTheme = darkTheme)
    appearanceSynthesizeGrayscaleRows(prefs = prefs, darkTheme = darkTheme)
}

private fun androidx.compose.foundation.lazy.LazyListScope.appearanceIconPackRow(
    prefs: AppearancePrefs,
    darkTheme: Boolean,
    iconPackNames: Map<String, String>,
    showIconPackDialog: MutableState<Boolean>,
) {
    item(key = R.string.icon_pack, contentType = "SettingsRow") {
        SettingsRow(
            row =
                SettingsRowModel(
                    id = "icon_pack",
                    title = R.string.icon_pack,
                    icon = PlayingCards,
                    iconColor = SettingsTileColor.PINK,
                ),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.START,
            onClick = { showIconPackDialog.value = true },
            trailing = {
                Text(
                    text = iconPackNames[prefs.iconPack.value] ?: prefs.iconPack.value,
                    style = MaterialTheme.typography.labelLarge,
                )
            },
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.appearanceCompactIconRow(
    prefs: AppearancePrefs,
    darkTheme: Boolean,
) {
    item(key = R.string.compact_icon, contentType = "SettingsRow") {
        SettingsRow(
            row =
                SettingsRowModel(
                    id = "compact_icon",
                    title = R.string.compact_icon,
                    icon = HighDensity,
                    iconColor = SettingsTileColor.TEAL,
                ),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.CENTER,
            onClick = { prefs.compactIcon.value = !prefs.compactIcon.value },
            trailing = {
                Switch(
                    checked = prefs.compactIcon.value,
                    onCheckedChange = { prefs.compactIcon.value = it },
                )
            },
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.appearanceSynthesizeGrayscaleRows(
    prefs: AppearancePrefs,
    darkTheme: Boolean,
) {
    item(key = R.string.synthesize_adaptive_icons, contentType = "SettingsRow") {
        SettingsRow(
            row =
                SettingsRowModel(
                    id = "synthesize_adaptive_icons",
                    title = R.string.synthesize_adaptive_icons,
                    icon = Layers,
                    iconColor = SettingsTileColor.GREEN,
                ),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.CENTER,
            onClick = { prefs.synthesizeAdaptiveIcons.value = !prefs.synthesizeAdaptiveIcons.value },
            trailing = {
                Switch(
                    checked = prefs.synthesizeAdaptiveIcons.value,
                    onCheckedChange = { prefs.synthesizeAdaptiveIcons.value = it },
                )
            },
        )
    }
    item(key = R.string.grayscale_icon, contentType = "SettingsRow") {
        SettingsRow(
            row =
                SettingsRowModel(
                    id = "grayscale_icon",
                    title = R.string.grayscale_icon,
                    icon = FilterBAndW,
                    iconColor = SettingsTileColor.GRAY,
                ),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.END,
            onClick = { prefs.grayscaleIcon.value = !prefs.grayscaleIcon.value },
            trailing = {
                Switch(
                    checked = prefs.grayscaleIcon.value,
                    onCheckedChange = { prefs.grayscaleIcon.value = it },
                )
            },
        )
    }
}

@Composable
fun segmentedStaticShapes(
    index: Int,
    count: Int,
): ListItemShapes {
    val seg = ListItemDefaults.segmentedShapes(index = index, count = count)
    return ListItemShapes(
        shape = seg.shape,
        selectedShape = seg.shape,
        pressedShape = seg.pressedShape,
        focusedShape = seg.focusedShape,
        hoveredShape = seg.hoveredShape,
        draggedShape = seg.draggedShape,
    )
}
