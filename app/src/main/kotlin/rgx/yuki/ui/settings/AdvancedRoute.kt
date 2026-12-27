@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package rgx.yuki.ui.settings

import android.content.Context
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rgx.yuki.R
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings
import rgx.yuki.ui.RowTokens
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
import rgx.yuki.ui.theme.rememberAppDarkTheme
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
        AdvancedScreen(navigator = navigator, onBack = onBack, prefs = prefs, dialogState = dialogState)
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
            AdvancedList(
                prefs = prefs,
                darkTheme = darkTheme,
                dialogState = dialogState,
            )
        }
    }
}

@Composable
private fun AdvancedListContent(
    prefs: AdvancedPrefs,
    darkTheme: Boolean,
    showTileDialog: MutableState<Boolean>,
    showDynDialog: MutableState<Boolean>,
    dialogState: SettingsDialogState,
) {
    val context = LocalContext.current
    val tileEntries = context.resources.getStringArray(R.array.tile_action_entries)
    val tileIndex = YukiData.TILE_ACTION_VALUES.indexOf(prefs.tileAction.value)
    val tileSummary = tileEntries.getOrElse(tileIndex) { prefs.tileAction.value }
    val dynEntries = context.resources.getStringArray(R.array.dynamic_shortcut_entries)
    val dynIndex = YukiData.DYNAMIC_SHORTCUT_ACTIONS.indexOf(prefs.dynamicShortcutAction.value)
    val dynSummary = dynEntries.getOrElse(dynIndex) { prefs.dynamicShortcutAction.value }
    androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.fillMaxSize()) {
        advancedSearchPreferences(
            prefs = prefs,
            darkTheme = darkTheme,
            tileSummary = tileSummary,
            showTileDialog = showTileDialog,
        )
        item(key = "gap1", contentType = "Spacer") {
            Spacer(modifier = Modifier.height(RowTokens.BetweenGroupsGap))
        }
        advancedShortcutPreferences(
            darkTheme = darkTheme,
            dynSummary = dynSummary,
            showDynDialog = showDynDialog,
            dialogState = dialogState,
        )
    }
}

@Composable
private fun AdvancedList(
    prefs: AdvancedPrefs,
    darkTheme: Boolean,
    dialogState: SettingsDialogState,
) {
    val context = LocalContext.current
    val tileEntries = context.resources.getStringArray(R.array.tile_action_entries)
    val tileIndex = YukiData.TILE_ACTION_VALUES.indexOf(prefs.tileAction.value)
    val tileSummary = tileEntries.getOrElse(tileIndex) { prefs.tileAction.value }
    val showTileDialog = remember { mutableStateOf(false) }
    val dynEntries = context.resources.getStringArray(R.array.dynamic_shortcut_entries)
    val dynIndex = YukiData.DYNAMIC_SHORTCUT_ACTIONS.indexOf(prefs.dynamicShortcutAction.value)
    val dynSummary = dynEntries.getOrElse(dynIndex) { prefs.dynamicShortcutAction.value }
    val showDynDialog = remember { mutableStateOf(false) }

    AdvancedListContent(
        prefs = prefs,
        darkTheme = darkTheme,
        showTileDialog = showTileDialog,
        showDynDialog = showDynDialog,
        dialogState = dialogState,
    )
    AdvancedDialogs(
        prefs = prefs,
        tileEntries = tileEntries,
        showTileDialog = showTileDialog,
        dynEntries = dynEntries,
        showDynDialog = showDynDialog,
    )
}

@Composable
private fun AdvancedDialogs(
    prefs: AdvancedPrefs,
    tileEntries: Array<String>,
    showTileDialog: MutableState<Boolean>,
    dynEntries: Array<String>,
    showDynDialog: MutableState<Boolean>,
) {
    if (showTileDialog.value) {
        AlertDialog(
            onDismissRequest = { showTileDialog.value = false },
            title = { Text(text = stringResource(R.string.tile_action)) },
            text = {
                Column {
                    YukiData.TILE_ACTION_VALUES.forEachIndexed { index, value ->
                        TextButton(
                            onClick = {
                                prefs.tileAction.value = value
                                showTileDialog.value = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = tileEntries.getOrElse(index) { value })
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showTileDialog.value = false }) { Text(text = stringResource(android.R.string.cancel)) }
            },
        )
    }
    if (showDynDialog.value) {
        AlertDialog(
            onDismissRequest = { showDynDialog.value = false },
            title = { Text(text = stringResource(R.string.dynamic_shortcut_action)) },
            text = {
                Column {
                    YukiData.DYNAMIC_SHORTCUT_ACTIONS.forEachIndexed { index, value ->
                        TextButton(
                            onClick = {
                                prefs.dynamicShortcutAction.value = value
                                showDynDialog.value = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = dynEntries.getOrElse(index) { value })
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showDynDialog.value = false }) { Text(text = stringResource(android.R.string.cancel)) }
            },
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.advancedSearchPreferences(
    prefs: AdvancedPrefs,
    darkTheme: Boolean,
    tileSummary: String,
    showTileDialog: MutableState<Boolean>,
) {
    item(key = R.string.fuzzy_search, contentType = "SettingsRow") {
        SettingsRow(
            row =
                SettingsRowModel(id = "fuzzy_search", title = R.string.fuzzy_search, icon = ManageSearch, iconColor = SettingsTileColor.PURPLE),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.START,
            onClick = { prefs.fuzzySearch.value = !prefs.fuzzySearch.value },
            trailing = {
                Switch(
                    checked = prefs.fuzzySearch.value,
                    onCheckedChange = { prefs.fuzzySearch.value = it },
                )
            },
        )
    }
    item(key = R.string.nine_key, contentType = "SettingsRow") {
        SettingsRow(
            row =
                SettingsRowModel(id = "nine_key", title = R.string.nine_key, icon = Dialpad, iconColor = SettingsTileColor.PURPLE),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.CENTER,
            onClick = { prefs.nineKeySearch.value = !prefs.nineKeySearch.value },
            trailing = {
                Switch(
                    checked = prefs.nineKeySearch.value,
                    onCheckedChange = { prefs.nineKeySearch.value = it },
                )
            },
        )
    }
    item(key = R.string.tile_action, contentType = "SettingsRow") {
        SettingsRow(
            row =
                SettingsRowModel(id = "tile_action", title = R.string.tile_action, icon = DashboardCustomize, iconColor = SettingsTileColor.PURPLE),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.END,
            onClick = { showTileDialog.value = true },
        )
        Text(
            text = tileSummary,
            modifier = Modifier.padding(start = 60.dp, top = 0.dp, bottom = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.advancedShortcutPreferences(
    darkTheme: Boolean,
    dynSummary: String,
    showDynDialog: MutableState<Boolean>,
    dialogState: SettingsDialogState,
) {
    item(key = "add_pin_shortcut", contentType = "SettingsRow") {
        SettingsRow(
            row =
                SettingsRowModel(id = "add_pin_shortcut", title = R.string.action_add_pin_shortcut, icon = Shortcut, iconColor = SettingsTileColor.PURPLE),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.START,
            onClick = { dialogState.showPinShortcutDialog = true },
        )
    }
    item(key = R.string.dynamic_shortcut_action, contentType = "SettingsRow") {
        SettingsRow(
            row =
                SettingsRowModel(id = "dynamic_shortcut_action", title = R.string.dynamic_shortcut_action, icon = AppShortcut, iconColor = SettingsTileColor.PURPLE),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.CENTER,
            onClick = { showDynDialog.value = true },
        )
        Text(
            text = dynSummary,
            modifier = Modifier.padding(start = 60.dp, top = 0.dp, bottom = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    item(key = "clear_dynamic_shortcuts", contentType = "SettingsRow") {
        SettingsRow(
            row =
                SettingsRowModel(id = "clear_dynamic_shortcuts", title = R.string.action_clear_dynamic_shortcuts, icon = CleaningServices, iconColor = SettingsTileColor.PURPLE),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.END,
            onClick = {
                Shortcuts.removeAllDynamicShortcuts()
                Shortcuts.addDynamicShortcutAction(YukiSettings.dynamicShortcutAction)
            },
        )
    }
}
