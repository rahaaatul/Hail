@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package rgx.yuki.ui.settings

import android.content.Context
import android.content.Intent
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.zhanghai.compose.preference.ListPreference
import me.zhanghai.compose.preference.ListPreferenceType
import me.zhanghai.compose.preference.ProvidePreferenceTheme
import me.zhanghai.compose.preference.SwitchPreference
import me.zhanghai.compose.preference.preference
import rgx.yuki.R
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings
import rgx.yuki.ui.components.YukiBarLarge
import rgx.yuki.ui.components.isCompactWidth
import rgx.yuki.ui.icons.AppShortcut
import rgx.yuki.ui.icons.Apps
import rgx.yuki.ui.icons.ArrowBack
import rgx.yuki.ui.icons.CleaningServices
import rgx.yuki.ui.icons.DashboardCustomize
import rgx.yuki.ui.icons.Dialpad
import rgx.yuki.ui.icons.ManageSearch
import rgx.yuki.ui.icons.Shortcut
import rgx.yuki.ui.navigation.Navigator
import rgx.yuki.ui.theme.AppTheme
import rgx.yuki.utils.SettingsData
import rgx.yuki.utils.Shortcuts

private data class AdvancedPrefs(
    val fuzzySearch: MutableState<Boolean>,
    val nineKeySearch: MutableState<Boolean>,
    val tileAction: MutableState<String>,
    val dynamicShortcutAction: MutableState<String>,
)

@Composable
fun AdvancedRoute(
    navigator: Navigator? = null,
    onBack: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val settingsState = YukiSettings.settingsData.collectAsStateWithLifecycle()

    val fuzzySearchState = rememberSettingState(settingsState, SettingsData::fuzzySearch) { YukiSettings.fuzzySearch = it }
    val nineKeySearchState = rememberSettingState(settingsState, SettingsData::nineKeySearch) { YukiSettings.nineKeySearch = it }
    val tileActionState = rememberSettingState(settingsState, SettingsData::tileAction) { YukiSettings.tileAction = it }
    val dynamicShortcutActionState =
        rememberSettingState(settingsState, SettingsData::dynamicShortcutAction) { value ->
            YukiSettings.dynamicShortcutAction = value
            Shortcuts.removeAllDynamicShortcuts()
            Shortcuts.addDynamicShortcutAction(value)
        }

    val dialogState = remember { SettingsDialogState() }

    val prefs =
        AdvancedPrefs(
            fuzzySearch = fuzzySearchState,
            nineKeySearch = nineKeySearchState,
            tileAction = tileActionState,
            dynamicShortcutAction = dynamicShortcutActionState,
        )

    AppTheme {
        ProvidePreferenceTheme {
            AdvancedScreen(navigator = navigator, onBack = onBack, prefs = prefs, dialogState = dialogState)
        }
        SettingsDialogs(state = dialogState, context = context, scope = scope)
    }
}

@Composable
private fun AdvancedScreen(
    navigator: Navigator?,
    onBack: (() -> Unit)? = null,
    prefs: AdvancedPrefs,
    dialogState: SettingsDialogState,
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
                title = { Text(text = stringResource(R.string.title_advanced)) },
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
                    advancedSearchPreferences(context = context, prefs = prefs)
                    advancedShortcutPreferences(context = context, prefs = prefs, dialogState = dialogState)
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.advancedSearchPreferences(
    context: Context,
    prefs: AdvancedPrefs,
) {
    item(key = R.string.fuzzy_search, contentType = "SwitchPreference") {
        SwitchPreference(
            value = prefs.fuzzySearch.value,
            onValueChange = { prefs.fuzzySearch.value = it },
            title = { Text(text = stringResource(R.string.fuzzy_search)) },
            icon = { Icon(imageVector = ManageSearch, contentDescription = null) },
        )
    }
    item(key = R.string.nine_key, contentType = "SwitchPreference") {
        SwitchPreference(
            value = prefs.nineKeySearch.value,
            onValueChange = { prefs.nineKeySearch.value = it },
            title = { Text(text = stringResource(R.string.nine_key)) },
            icon = { Icon(imageVector = Dialpad, contentDescription = null) },
        )
    }
    item(key = R.string.tile_action, contentType = "ListPreference") {
        val entries = context.resources.getStringArray(R.array.tile_action_entries)
        ListPreference(
            value = prefs.tileAction.value,
            onValueChange = { prefs.tileAction.value = it },
            values = YukiData.TILE_ACTION_VALUES,
            title = { Text(text = stringResource(R.string.tile_action)) },
            icon = { Icon(imageVector = DashboardCustomize, contentDescription = null) },
            summary = { Text(text = entries.getOrElse(YukiData.TILE_ACTION_VALUES.indexOf(prefs.tileAction.value)) { prefs.tileAction.value }) },
            type = ListPreferenceType.DROPDOWN_MENU,
            valueToText = { AnnotatedString(it) },
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.advancedShortcutPreferences(
    context: Context,
    prefs: AdvancedPrefs,
    dialogState: SettingsDialogState,
) {
    item { HorizontalDivider() }
    preference(
        key = "add_pin_shortcut",
        title = { Text(text = stringResource(R.string.action_add_pin_shortcut)) },
        icon = {
            Icon(
                imageVector = Shortcut,
                contentDescription = null,
                modifier =
                    Modifier.scale(
                        scaleX = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f,
                        scaleY = 1f,
                    ),
            )
        },
        onClick = { dialogState.showPinShortcutDialog = true },
    )
    item(key = R.string.dynamic_shortcut_action, contentType = "ListPreference") {
        val entries = context.resources.getStringArray(R.array.dynamic_shortcut_entries)
        ListPreference(
            value = prefs.dynamicShortcutAction.value,
            onValueChange = { prefs.dynamicShortcutAction.value = it },
            values = YukiData.DYNAMIC_SHORTCUT_ACTIONS,
            title = { Text(text = stringResource(R.string.dynamic_shortcut_action)) },
            icon = { Icon(imageVector = AppShortcut, contentDescription = null) },
            summary = { Text(text = entries.getOrElse(YukiData.DYNAMIC_SHORTCUT_ACTIONS.indexOf(prefs.dynamicShortcutAction.value)) { prefs.dynamicShortcutAction.value }) },
            type = ListPreferenceType.DROPDOWN_MENU,
            valueToText = { AnnotatedString(it) },
        )
    }
    preference(
        key = "clear_dynamic_shortcuts",
        title = { Text(text = stringResource(R.string.action_clear_dynamic_shortcuts)) },
        icon = { Icon(imageVector = CleaningServices, contentDescription = null) },
        onClick = {
            Shortcuts.removeAllDynamicShortcuts()
            Shortcuts.addDynamicShortcutAction(YukiSettings.dynamicShortcutAction)
        },
    )
}
