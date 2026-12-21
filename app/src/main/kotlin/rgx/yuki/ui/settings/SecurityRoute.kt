@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package rgx.yuki.ui.settings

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
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.zhanghai.compose.preference.ProvidePreferenceTheme
import me.zhanghai.compose.preference.SwitchPreference
import rgx.yuki.R
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiSettings
import rgx.yuki.ui.components.YukiBarLarge
import rgx.yuki.ui.components.isCompactWidth
import rgx.yuki.ui.icons.ArrowBack
import rgx.yuki.ui.icons.Fingerprint
import rgx.yuki.ui.navigation.Navigator
import rgx.yuki.ui.theme.AppTheme
import rgx.yuki.utils.SettingsData
import rgx.yuki.utils.Shortcuts

@Composable
fun SecurityRoute(
    navigator: Navigator? = null,
    onBack: (() -> Unit)? = null,
) {
    val settingsState = YukiSettings.settingsData.collectAsStateWithLifecycle()
    val biometricLoginState =
        rememberSettingState(settingsState, SettingsData::biometricLogin) { value ->
            YukiSettings.biometricLogin = value
            if (value) {
                Shortcuts.removeAllDynamicShortcuts()
                Shortcuts.addDynamicShortcutAction(YukiSettings.dynamicShortcutAction)
            }
        }

    AppTheme {
        ProvidePreferenceTheme {
            SecurityScreen(
                navigator = navigator,
                onBack = onBack,
                biometricLoginState = biometricLoginState,
            )
        }
    }
}

@Composable
private fun SecurityScreen(
    navigator: Navigator?,
    onBack: (() -> Unit)? = null,
    biometricLoginState: MutableState<Boolean>,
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
                title = { Text(text = stringResource(R.string.title_security)) },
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
                    item(key = R.string.action_biometric, contentType = "SwitchPreference") {
                        SwitchPreference(
                            value = biometricLoginState.value,
                            onValueChange = { biometricLoginState.value = it },
                            title = { Text(text = stringResource(R.string.action_biometric)) },
                            icon = { Icon(imageVector = Fingerprint, contentDescription = null) },
                        )
                    }
                }
            }
        }
    }
}
