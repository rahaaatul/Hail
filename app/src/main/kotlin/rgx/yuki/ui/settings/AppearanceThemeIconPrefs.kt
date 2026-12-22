package rgx.yuki.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import rgx.yuki.R
import rgx.yuki.ui.icons.Apps
import rgx.yuki.ui.icons.DarkMode
import rgx.yuki.ui.icons.DashboardCustomize
import rgx.yuki.ui.icons.FilterBAndW
import rgx.yuki.ui.icons.Layers
import rgx.yuki.ui.icons.Palette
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
        SettingsRow(
            row =
                SettingsRowModel(
                    id = "animation_speed",
                    title = R.string.animation_speed,
                    icon = TextFields,
                    iconColor = SettingsTileColor.PURPLE,
                ),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.END,
            trailing = { AnimationSpeedGroup(prefs = prefs) },
        )
    }
}

@Composable
private fun AnimationSpeedGroup(prefs: AppearancePrefs) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        listOf("Fast", "Default", "Slow").forEachIndexed { i, label ->
            ToggleButton(
                checked = prefs.animationSpeed.value == i,
                onCheckedChange = { if (it) prefs.animationSpeed.value = i },
                shapes =
                    when (i) {
                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        2 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    },
                modifier = Modifier.weight(1f),
            ) {
                Text(label)
            }
        }
    }
}

fun androidx.compose.foundation.lazy.LazyListScope.appearanceIconPreferences(
    prefs: AppearancePrefs,
    darkTheme: Boolean,
    iconPackNames: Map<String, String>,
    showIconPackDialog: MutableState<Boolean>,
) {
    item(key = "gap_icon", contentType = "Spacer") {
        Spacer(modifier = Modifier.height(SettingsTokens.BetweenGroupsGap))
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
                    icon = Palette,
                    iconColor = SettingsTileColor.PINK,
                ),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.START,
            onClick = { showIconPackDialog.value = true },
            trailing = { Text(text = iconPackNames[prefs.iconPack.value] ?: prefs.iconPack.value) },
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
                    icon = Apps,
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
