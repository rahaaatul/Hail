@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package rgx.yuki.ui.settings

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rgx.yuki.R
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings
import rgx.yuki.ui.components.YukiBarLarge
import rgx.yuki.ui.components.isCompactWidth
import rgx.yuki.ui.icons.Apps
import rgx.yuki.ui.icons.ArrowBack
import rgx.yuki.ui.icons.DarkMode
import rgx.yuki.ui.icons.DashboardCustomize
import rgx.yuki.ui.icons.FilterBAndW
import rgx.yuki.ui.icons.Layers
import rgx.yuki.ui.icons.Palette
import rgx.yuki.ui.icons.TextFields
import rgx.yuki.ui.navigation.Navigator
import rgx.yuki.ui.navigation.ThemeKey
import rgx.yuki.ui.theme.AppTheme
import rgx.yuki.ui.theme.rememberAppDarkTheme
import rgx.yuki.utils.AppIconCache
import rgx.yuki.utils.Packages
import rgx.yuki.utils.SettingsData
import rgx.yuki.utils.Target

@Composable
fun AppearanceRoute(
    navigator: Navigator? = null,
    onBack: (() -> Unit)? = null,
) {
    val scope = rememberCoroutineScope()
    val settingsState = YukiSettings.settingsData.collectAsStateWithLifecycle()

    val (iconPackValuesState, iconPackNamesState) = rememberIconPackState(scope)
    val iconPackState =
        rememberSettingState(settingsState, SettingsData::iconPack) { value ->
            YukiSettings.iconPack = value
            AppIconCache.clear()
        }
    val grayscaleIconState = rememberSettingState(settingsState, SettingsData::grayscaleIcon) { YukiSettings.grayscaleIcon = it }
    val hideSectionHeadersState = rememberSettingState(settingsState, SettingsData::hideSectionHeaders) { YukiSettings.hideSectionHeaders = it }
    val compactIconState = rememberSettingState(settingsState, SettingsData::compactIcon) { YukiSettings.compactIcon = it }
    val synthesizeAdaptiveIconsState = rememberSettingState(settingsState, SettingsData::synthesizeAdaptiveIcons) { YukiSettings.synthesizeAdaptiveIcons = it }
    val animationSpeedState = rememberSettingState(settingsState, SettingsData::themeAnimationSpeed) { YukiSettings.themeAnimationSpeed = it }

    val prefs =
        AppearancePrefs(
            iconPackValues = iconPackValuesState.value,
            iconPackNames = iconPackNamesState.value,
            iconPack = iconPackState,
            grayscaleIcon = grayscaleIconState,
            hideSectionHeaders = hideSectionHeadersState,
            compactIcon = compactIconState,
            synthesizeAdaptiveIcons = synthesizeAdaptiveIconsState,
            animationSpeed = animationSpeedState,
        )

    AppTheme {
        AppearanceScreen(navigator = navigator, onBack = onBack, prefs = prefs)
    }
}

@Composable
private fun AppearanceScreen(
    navigator: Navigator?,
    onBack: (() -> Unit)? = null,
    prefs: AppearancePrefs,
) {
    val darkTheme = rememberAppDarkTheme()
    val scrollBehavior =
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
            snapAnimationSpec =
                spring(
                    dampingRatio = 0.8f,
                    stiffness = 380f,
                ),
        )
    Scaffold(
        modifier =
            Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            YukiBarLarge(
                title = { Text(text = stringResource(R.string.title_appearance)) },
                navigationIcon = {
                    if (isCompactWidth()) {
                        IconButton(onClick = { navigator?.let { it.goBack() } ?: onBack?.invoke() }) {
                            Icon(
                                imageVector = ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        contentWindowInsets =
            WindowInsets.safeDrawing.only(
                WindowInsetsSides.Horizontal,
            ),
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            AppearanceList(prefs = prefs, darkTheme = darkTheme, navigator = navigator)
        }
    }
}

@Composable
private fun AppearanceListContent(
    prefs: AppearancePrefs,
    darkTheme: Boolean,
    navigator: Navigator?,
    showIconPackDialog: MutableState<Boolean>,
) {
    val iconPackNames = prefs.iconPackNames
    androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.fillMaxSize()) {
        appearanceThemePreferences(
            prefs = prefs,
            darkTheme = darkTheme,
            navigator = navigator,
        )
        item(key = "gap1", contentType = "Spacer") {
            Spacer(modifier = Modifier.height(SettingsTokens.BetweenGroupsGap))
        }
        appearanceIconPreferences(
            prefs = prefs,
            darkTheme = darkTheme,
            iconPackNames = iconPackNames,
            showIconPackDialog = showIconPackDialog,
        )
        item(key = "gap2", contentType = "Spacer") {
            Spacer(modifier = Modifier.height(SettingsTokens.BetweenGroupsGap))
        }
        item(key = R.string.hide_section_headers, contentType = "SettingsRow") {
            SettingsRow(
                row =
                    SettingsRowModel(id = "hide_section_headers", title = R.string.hide_section_headers, icon = DashboardCustomize, iconColor = SettingsTileColor.PINK),
                darkTheme = darkTheme,
                shapeState = SettingsShapeState.ALL,
                onClick = { prefs.hideSectionHeaders.value = !prefs.hideSectionHeaders.value },
                trailing = {
                    Switch(
                        checked = prefs.hideSectionHeaders.value,
                        onCheckedChange = { prefs.hideSectionHeaders.value = it },
                    )
                },
            )
        }
    }
}

@Composable
private fun AppearanceList(
    prefs: AppearancePrefs,
    darkTheme: Boolean,
    navigator: Navigator? = null,
) {
    val showIconPackDialog = remember { mutableStateOf(false) }
    val iconPackNames = prefs.iconPackNames

    AppearanceListContent(
        prefs = prefs,
        darkTheme = darkTheme,
        navigator = navigator,
        showIconPackDialog = showIconPackDialog,
    )
    AppearanceIconPackDialog(prefs = prefs, showIconPackDialog = showIconPackDialog)
}

@Composable
private fun AppearanceIconPackDialog(
    prefs: AppearancePrefs,
    showIconPackDialog: MutableState<Boolean>,
) {
    if (showIconPackDialog.value) {
        AlertDialog(
            onDismissRequest = { showIconPackDialog.value = false },
            title = { Text(text = stringResource(R.string.icon_pack)) },
            text = {
                Column {
                    prefs.iconPackValues.forEach { value ->
                        TextButton(
                            onClick = {
                                prefs.iconPack.value = value
                                showIconPackDialog.value = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = prefs.iconPackNames[value] ?: value)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showIconPackDialog.value = false }) { Text(text = stringResource(android.R.string.cancel)) }
            },
        )
    }
}

@Composable
private fun rememberIconPackState(scope: kotlinx.coroutines.CoroutineScope): Pair<MutableState<List<String>>, MutableState<Map<String, String>>> {
    val iconPackValuesState = remember { mutableStateOf(listOf(YukiData.ACTION_NONE)) }
    val iconPackNamesState = remember { mutableStateOf(mapOf<String, String>()) }
    androidx.compose.runtime.SideEffect {
        if (iconPackValuesState.value.size == 1) {
            scope.launch(Dispatchers.IO) {
                val values =
                    mutableListOf(YukiData.ACTION_NONE).apply {
                        addAll(
                            Intent(Intent.ACTION_MAIN)
                                .addCategory("com.anddoes.launcher.THEME")
                                .let {
                                    if (Target.T) {
                                        app.packageManager.queryIntentActivities(
                                            it,
                                            PackageManager.ResolveInfoFlags.of(0),
                                        )
                                    } else {
                                        app.packageManager.queryIntentActivities(it, 0)
                                    }
                                }.map { it.activityInfo.packageName },
                        )
                    }
                val names =
                    values.associateWith { pack ->
                        if (pack == YukiData.ACTION_NONE) {
                            app.getString(R.string.action_none)
                        } else {
                            Packages.getApplicationInfoOrNull(pack)?.loadLabel(app.packageManager)?.toString() ?: pack
                        }
                    }
                withContext(Dispatchers.Main) {
                    iconPackValuesState.value = values
                    iconPackNamesState.value = names
                }
            }
        }
    }
    return iconPackValuesState to iconPackNamesState
}
