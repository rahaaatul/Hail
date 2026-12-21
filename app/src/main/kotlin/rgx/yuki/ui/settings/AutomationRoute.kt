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
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import me.zhanghai.compose.preference.ProvidePreferenceTheme
import me.zhanghai.compose.preference.SliderPreference
import me.zhanghai.compose.preference.SwitchPreference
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
        ProvidePreferenceTheme {
            AutomationScreen(navigator = navigator, onBack = onBack, prefs = prefs)
        }
    }
}

@Composable
private fun AutomationScreen(
    navigator: Navigator?,
    onBack: (() -> Unit)? = null,
    prefs: AutomationPrefs,
) {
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
            ProvidePreferenceTheme {
                androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.fillMaxSize()) {
                    automationPreferences(prefs = prefs)
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.automationPreferences(prefs: AutomationPrefs) {
    item(key = R.string.auto_freeze_after_lock, contentType = "SwitchPreference") {
        SwitchPreference(
            value = prefs.autoFreezeAfterLock.value,
            onValueChange = { prefs.autoFreezeAfterLock.value = it },
            title = { Text(text = stringResource(R.string.auto_freeze_after_lock)) },
            icon = { Icon(imageVector = ScreenLockPortrait, contentDescription = null) },
        )
    }
    item(key = R.string.auto_freeze_delay, contentType = "SliderPreference") {
        SliderPreference(
            state = prefs.autoFreezeDelay,
            title = { Text(text = stringResource(R.string.auto_freeze_delay)) },
            valueRange = 0f..30f,
            valueSteps = 29,
            enabled = prefs.autoFreezeAfterLock.value,
            icon = { Icon(imageVector = LockClock, contentDescription = null) },
            valueText = { Text(text = "%.0f".format(prefs.autoFreezeDelay.value)) },
        )
    }
    item(key = R.string.skip_while_charging, contentType = "SwitchPreference") {
        SwitchPreference(
            value = prefs.skipWhileCharging.value,
            onValueChange = { prefs.skipWhileCharging.value = it },
            title = { Text(text = stringResource(R.string.skip_while_charging)) },
            enabled = prefs.autoFreezeAfterLock.value,
            icon = { Icon(imageVector = BatteryChargingFull, contentDescription = null) },
        )
    }
    item(key = R.string.skip_foreground_app, contentType = "SwitchPreference") {
        SwitchPreference(
            value = prefs.skipForegroundApp.value,
            onValueChange = { prefs.skipForegroundApp.value = it },
            title = { Text(text = stringResource(R.string.skip_foreground_app)) },
            enabled = prefs.autoFreezeAfterLock.value,
            icon = { Icon(imageVector = Android, contentDescription = null) },
        )
    }
    item(key = R.string.skip_notifying_app, contentType = "SwitchPreference") {
        SwitchPreference(
            value = prefs.skipNotifyingApp.value,
            onValueChange = { prefs.skipNotifyingApp.value = it },
            title = { Text(text = stringResource(R.string.skip_notifying_app)) },
            enabled = prefs.autoFreezeAfterLock.value,
            icon = { Icon(imageVector = NotificationsActive, contentDescription = null) },
        )
    }
}
