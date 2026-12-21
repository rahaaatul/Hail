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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.zhanghai.compose.preference.ListPreference
import me.zhanghai.compose.preference.ListPreferenceType
import me.zhanghai.compose.preference.ProvidePreferenceTheme
import me.zhanghai.compose.preference.SliderPreference
import me.zhanghai.compose.preference.SwitchPreference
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
import rgx.yuki.ui.theme.AppTheme
import rgx.yuki.utils.AppIconCache
import rgx.yuki.utils.Packages
import rgx.yuki.utils.SettingsData
import rgx.yuki.utils.Target

private data class AppearancePrefs(
    val appTheme: MutableState<String>,
    val iconPackValues: List<String>,
    val iconPackNames: Map<String, String>,
    val iconPack: MutableState<String>,
    val grayscaleIcon: MutableState<Boolean>,
    val hideSectionHeaders: MutableState<Boolean>,
    val compactIcon: MutableState<Boolean>,
    val synthesizeAdaptiveIcons: MutableState<Boolean>,
    val homeFontSize: MutableState<Float>,
)

@Composable
fun AppearanceRoute(
    navigator: Navigator? = null,
    onBack: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settingsState = YukiSettings.settingsData.collectAsStateWithLifecycle()

    val appThemeState =
        rememberSettingState(settingsState, SettingsData::appTheme) { value ->
            YukiSettings.appTheme = value
            app.setAppTheme(value)
        }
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
    val homeFontSizeState = rememberSettingState(settingsState, SettingsData::homeFontSize) { YukiSettings.homeFontSize = it }

    val prefs =
        AppearancePrefs(
            appTheme = appThemeState,
            iconPackValues = iconPackValuesState.value,
            iconPackNames = iconPackNamesState.value,
            iconPack = iconPackState,
            grayscaleIcon = grayscaleIconState,
            hideSectionHeaders = hideSectionHeadersState,
            compactIcon = compactIconState,
            synthesizeAdaptiveIcons = synthesizeAdaptiveIconsState,
            homeFontSize = homeFontSizeState,
        )

    AppTheme {
        ProvidePreferenceTheme {
            AppearanceScreen(navigator = navigator, onBack = onBack, prefs = prefs)
        }
    }
}

@Composable
private fun AppearanceScreen(
    navigator: Navigator?,
    onBack: (() -> Unit)? = null,
    prefs: AppearancePrefs,
) {
    val context = LocalContext.current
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
            ProvidePreferenceTheme {
                androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.fillMaxSize()) {
                    appearanceThemePreferences(context = context, prefs = prefs)
                    appearanceIconPreferences(prefs = prefs)
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.appearanceThemePreferences(
    context: Context,
    prefs: AppearancePrefs,
) {
    item(key = R.string.app_theme, contentType = "ListPreference") {
        val entries = context.resources.getStringArray(R.array.app_theme_entries)
        ListPreference(
            value = prefs.appTheme.value,
            onValueChange = { prefs.appTheme.value = it },
            values = YukiData.APP_THEME_VALUES,
            title = { Text(text = stringResource(R.string.app_theme)) },
            icon = { Icon(imageVector = DarkMode, contentDescription = null) },
            summary = { Text(text = entries.getOrElse(YukiData.APP_THEME_VALUES.indexOf(prefs.appTheme.value)) { prefs.appTheme.value }) },
            type = ListPreferenceType.DROPDOWN_MENU,
            valueToText = { AnnotatedString(it) },
        )
    }
    item(key = R.string.home_font_size, contentType = "SliderPreference") {
        SliderPreference(
            state = prefs.homeFontSize,
            title = { Text(text = stringResource(R.string.home_font_size)) },
            valueRange = 11f..16f,
            valueSteps = 4,
            icon = { Icon(imageVector = TextFields, contentDescription = null) },
            valueText = { Text(text = "%.0f".format(prefs.homeFontSize.value)) },
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.appearanceIconPreferences(prefs: AppearancePrefs) {
    item { HorizontalDivider() }
    item(key = R.string.icon_pack, contentType = "ListPreference") {
        val names = prefs.iconPackNames
        ListPreference(
            value = prefs.iconPack.value,
            onValueChange = { prefs.iconPack.value = it },
            values = prefs.iconPackValues,
            title = { Text(text = stringResource(R.string.icon_pack)) },
            icon = { Icon(imageVector = Palette, contentDescription = null) },
            summary = { Text(text = names[prefs.iconPack.value] ?: prefs.iconPack.value) },
            type = ListPreferenceType.DROPDOWN_MENU,
            valueToText = { AnnotatedString(names[it] ?: it) },
        )
    }
    item(key = R.string.compact_icon, contentType = "SwitchPreference") {
        SwitchPreference(
            value = prefs.compactIcon.value,
            onValueChange = { prefs.compactIcon.value = it },
            title = { Text(text = stringResource(R.string.compact_icon)) },
            icon = { Icon(imageVector = Apps, contentDescription = null) },
        )
    }
    item(key = R.string.synthesize_adaptive_icons, contentType = "SwitchPreference") {
        SwitchPreference(
            value = prefs.synthesizeAdaptiveIcons.value,
            onValueChange = { prefs.synthesizeAdaptiveIcons.value = it },
            title = { Text(text = stringResource(R.string.synthesize_adaptive_icons)) },
            icon = { Icon(imageVector = Layers, contentDescription = null) },
        )
    }
    item(key = R.string.grayscale_icon, contentType = "SwitchPreference") {
        SwitchPreference(
            value = prefs.grayscaleIcon.value,
            onValueChange = { prefs.grayscaleIcon.value = it },
            title = { Text(text = stringResource(R.string.grayscale_icon)) },
            icon = { Icon(imageVector = FilterBAndW, contentDescription = null) },
        )
    }
    item { HorizontalDivider() }
    item(key = R.string.hide_section_headers, contentType = "SwitchPreference") {
        SwitchPreference(
            value = prefs.hideSectionHeaders.value,
            onValueChange = { prefs.hideSectionHeaders.value = it },
            title = { Text(text = stringResource(R.string.hide_section_headers)) },
            icon = { Icon(imageVector = DashboardCustomize, contentDescription = null) },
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
