@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package rgx.yuki.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import rgx.yuki.R
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiSettings
import rgx.yuki.ui.components.YukiBarLarge
import rgx.yuki.ui.components.isCompactWidth
import rgx.yuki.ui.icons.Android
import rgx.yuki.ui.icons.ArrowBack
import rgx.yuki.ui.icons.BatteryChargingFull
import rgx.yuki.ui.icons.LockClock
import rgx.yuki.ui.icons.NotificationsActive
import rgx.yuki.ui.icons.ScreenLockPortrait
import rgx.yuki.ui.navigation.Navigator
import rgx.yuki.ui.theme.AppTheme
import rgx.yuki.ui.theme.rememberAppDarkTheme
import rgx.yuki.utils.SettingsData
import rgx.yuki.utils.YukiSystem

private data class AutomationPrefs(
    val autoFreezeAfterLock: MutableState<Boolean>,
    val autoFreezeDelay: MutableState<Float>,
    val skipWhileCharging: MutableState<Boolean>,
    val skipForegroundApp: MutableState<Boolean>,
    val skipNotifyingApp: MutableState<Boolean>,
)

@Composable
fun AutomationRoute(
    navigator: Navigator? = null,
    onBack: (() -> Unit)? = null,
) {
    val context = LocalContext.current

    val settingsState = YukiSettings.settingsData.collectAsStateWithLifecycle()

    val autoFreezeAfterLockState =
        rememberSettingState(settingsState, SettingsData::autoFreezeAfterLock) { value ->
            YukiSettings.autoFreezeAfterLock = value
            app.setAutoFreezeService(value)
        }
    val autoFreezeDelayState = rememberSettingState(settingsState, SettingsData::autoFreezeDelay) { YukiSettings.autoFreezeDelay = it }
    val skipWhileChargingState = rememberSettingState(settingsState, SettingsData::skipWhileCharging) { YukiSettings.skipWhileCharging = it }
    val skipForegroundAppState =
        rememberSettingState(settingsState, SettingsData::skipForegroundApp) { value ->
            if (value && !YukiSystem.checkOpUsageStats(context)) {
                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } else {
                YukiSettings.skipForegroundApp = value
            }
        }
    val skipNotifyingAppState =
        rememberSettingState(settingsState, SettingsData::skipNotifyingApp) { value ->
            val isGranted =
                NotificationManagerCompat
                    .getEnabledListenerPackages(context)
                    .contains(context.packageName)
            if (value && !isGranted) {
                app.setAutoFreezeServiceEnabled(true)
                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } else {
                YukiSettings.skipNotifyingApp = value
            }
        }

    val prefs =
        AutomationPrefs(
            autoFreezeAfterLock = autoFreezeAfterLockState,
            autoFreezeDelay = autoFreezeDelayState,
            skipWhileCharging = skipWhileChargingState,
            skipForegroundApp = skipForegroundAppState,
            skipNotifyingApp = skipNotifyingAppState,
        )

    AppTheme {
        AutomationScreen(navigator = navigator, onBack = onBack, prefs = prefs)
    }
}

@Composable
private fun AutomationList(
    prefs: AutomationPrefs,
    darkTheme: Boolean,
) {
    val showDelayDialog = remember { mutableStateOf(false) }
    androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.fillMaxSize()) {
        automationPreferences(
            prefs = prefs,
            darkTheme = darkTheme,
            showDelayDialog = showDelayDialog,
        )
        if (showDelayDialog.value) {
            item(key = "delay_dialog", contentType = "Dialog") {
                AlertDialog(
                    onDismissRequest = { showDelayDialog.value = false },
                    title = { Text(text = stringResource(R.string.auto_freeze_delay)) },
                    text = {
                        val sliderState =
                            rememberSliderState(
                                value = prefs.autoFreezeDelay.value,
                                steps = 0,
                                trackRange = 0f..30f,
                            )
                        Slider(
                            state = sliderState,
                            onValueChange = { prefs.autoFreezeDelay.value = it },
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { showDelayDialog.value = false }) { Text(text = stringResource(android.R.string.ok)) }
                    },
                )
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.automationPreferences(
    prefs: AutomationPrefs,
    darkTheme: Boolean,
    showDelayDialog: MutableState<Boolean>,
) {
    val enabled = prefs.autoFreezeAfterLock.value
    automationFreezePreferences(prefs = prefs, darkTheme = darkTheme, enabled = enabled, showDelayDialog = showDelayDialog)
    automationSkipPreferences(prefs = prefs, darkTheme = darkTheme, enabled = enabled)
}

private fun androidx.compose.foundation.lazy.LazyListScope.automationFreezePreferences(
    prefs: AutomationPrefs,
    darkTheme: Boolean,
    enabled: Boolean,
    showDelayDialog: MutableState<Boolean>,
) {
    item(key = R.string.auto_freeze_after_lock, contentType = "SettingsRow") {
        SettingsRow(
            row = SettingsRowModel(id = "auto_freeze_after_lock", title = R.string.auto_freeze_after_lock, icon = ScreenLockPortrait, iconColor = SettingsTileColor.BROWN),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.START,
            onClick = { prefs.autoFreezeAfterLock.value = !prefs.autoFreezeAfterLock.value },
            trailing = {
                Switch(
                    checked = prefs.autoFreezeAfterLock.value,
                    onCheckedChange = { prefs.autoFreezeAfterLock.value = it },
                )
            },
        )
    }
    item(key = R.string.auto_freeze_delay, contentType = "SettingsRow") {
        SettingsRow(
            row = SettingsRowModel(id = "auto_freeze_delay", title = R.string.auto_freeze_delay, icon = LockClock, iconColor = SettingsTileColor.BROWN),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.CENTER,
            onClick = { if (enabled) showDelayDialog.value = true },
            trailing = {
                Text(
                    text = "%.0f".format(prefs.autoFreezeDelay.value),
                    style = MaterialTheme.typography.labelLarge,
                )
            },
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.automationSkipPreferences(
    prefs: AutomationPrefs,
    darkTheme: Boolean,
    enabled: Boolean,
) {
    item(key = R.string.skip_while_charging, contentType = "SettingsRow") {
        SettingsRow(
            row = SettingsRowModel(id = "skip_while_charging", title = R.string.skip_while_charging, icon = BatteryChargingFull, iconColor = SettingsTileColor.BROWN),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.CENTER,
            onClick = { if (enabled) prefs.skipWhileCharging.value = !prefs.skipWhileCharging.value },
            trailing = {
                Switch(
                    checked = prefs.skipWhileCharging.value,
                    onCheckedChange = { prefs.skipWhileCharging.value = it },
                    enabled = enabled,
                )
            },
        )
    }
    item(key = R.string.skip_foreground_app, contentType = "SettingsRow") {
        SettingsRow(
            row = SettingsRowModel(id = "skip_foreground_app", title = R.string.skip_foreground_app, icon = Android, iconColor = SettingsTileColor.BROWN),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.CENTER,
            onClick = { if (enabled) prefs.skipForegroundApp.value = !prefs.skipForegroundApp.value },
            trailing = {
                Switch(
                    checked = prefs.skipForegroundApp.value,
                    onCheckedChange = { prefs.skipForegroundApp.value = it },
                    enabled = enabled,
                )
            },
        )
    }
    item(key = R.string.skip_notifying_app, contentType = "SettingsRow") {
        SettingsRow(
            row = SettingsRowModel(id = "skip_notifying_app", title = R.string.skip_notifying_app, icon = NotificationsActive, iconColor = SettingsTileColor.BROWN),
            darkTheme = darkTheme,
            shapeState = SettingsShapeState.END,
            onClick = { if (enabled) prefs.skipNotifyingApp.value = !prefs.skipNotifyingApp.value },
            trailing = {
                Switch(
                    checked = prefs.skipNotifyingApp.value,
                    onCheckedChange = { prefs.skipNotifyingApp.value = it },
                    enabled = enabled,
                )
            },
        )
    }
}

@Composable
private fun AutomationScreen(
    navigator: Navigator?,
    onBack: (() -> Unit)? = null,
    prefs: AutomationPrefs,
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
                title = { Text(text = stringResource(R.string.title_automation)) },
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
            AutomationList(prefs = prefs, darkTheme = darkTheme)
        }
    }
}
