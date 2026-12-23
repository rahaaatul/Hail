package rgx.yuki.ui.main

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.biometric.AuthenticationRequest
import androidx.biometric.AuthenticationRequest.Companion.biometricRequest
import androidx.biometric.AuthenticationResult
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.compose.rememberAuthenticationLauncher
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldState
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import rgx.yuki.R
import rgx.yuki.YukiApp
import rgx.yuki.YukiSettings
import rgx.yuki.ui.about.AboutRoute
import rgx.yuki.ui.actions.ActionsRoute
import rgx.yuki.ui.apps.AppsRoute
import rgx.yuki.ui.apps.AppsUiState
import rgx.yuki.ui.home.HomeRoute
import rgx.yuki.ui.icons.AcUnit
import rgx.yuki.ui.icons.AccountTree
import rgx.yuki.ui.icons.SettingsOutline
import rgx.yuki.ui.licenses.LicensesRoute
import rgx.yuki.ui.navigation.AboutKey
import rgx.yuki.ui.navigation.ActionsKey
import rgx.yuki.ui.navigation.AdvancedKey
import rgx.yuki.ui.navigation.AppearanceKey
import rgx.yuki.ui.navigation.AppsKey
import rgx.yuki.ui.navigation.AutomationKey
import rgx.yuki.ui.navigation.DataKey
import rgx.yuki.ui.navigation.DeveloperKey
import rgx.yuki.ui.navigation.FontsKey
import rgx.yuki.ui.navigation.GeneralKey
import rgx.yuki.ui.navigation.HomeKey
import rgx.yuki.ui.navigation.LicensesKey
import rgx.yuki.ui.navigation.NavigationState
import rgx.yuki.ui.navigation.Navigator
import rgx.yuki.ui.navigation.PrivacyKey
import rgx.yuki.ui.navigation.SecurityKey
import rgx.yuki.ui.navigation.SettingsKey
import rgx.yuki.ui.navigation.SettingsSearchKey
import rgx.yuki.ui.navigation.ThemeKey
import rgx.yuki.ui.navigation.rememberNavigationState
import rgx.yuki.ui.navigation.toEntries
import rgx.yuki.ui.settings.AdvancedRoute
import rgx.yuki.ui.settings.AppearanceRoute
import rgx.yuki.ui.settings.AutomationRoute
import rgx.yuki.ui.settings.DataRoute
import rgx.yuki.ui.settings.DeveloperRoute
import rgx.yuki.ui.settings.FontsRoute
import rgx.yuki.ui.settings.GeneralRoute
import rgx.yuki.ui.settings.PrivacyRoute
import rgx.yuki.ui.settings.SecurityRoute
import rgx.yuki.ui.settings.SettingsRoute
import rgx.yuki.ui.settings.SettingsSearchRoute
import rgx.yuki.ui.settings.ThemeRoute
import rgx.yuki.ui.theme.AppTheme
import rgx.yuki.ui.theme.rememberAppDarkTheme
import rgx.yuki.utils.BiometricGate
import rgx.yuki.utils.DevicePolicy
import rgx.yuki.utils.UI
import androidx.compose.material3.AlertDialog as ComposeAlertDialog
import rgx.yuki.ui.icons.Settings as SettingsIcon

class MainActivity : ComponentActivity() {
    val appsUi = AppsUiState()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent { AppContent() }
        YukiApp.app.syncRootShell()
    }

    @Composable
    private fun AppContent() {
        val mainViewModel: MainViewModel = viewModel()
        val lifecycleOwner = LocalLifecycleOwner.current
        val launcher =
            rememberAuthenticationLauncher { result ->
                mainViewModel.isPromptShowing = false
                when (result) {
                    is AuthenticationResult.Success -> {
                        mainViewModel.isAuthenticated = true
                    }

                    is AuthenticationResult.Error -> {
                        UI.showToast(result.errString)
                        finishAndRemoveTask()
                    }

                    is AuthenticationResult.CustomFallbackSelected -> {
                        finishAndRemoveTask()
                    }
                }
            }
        LaunchedEffect(Unit) {
            authenticateIfNeeded(launcher, mainViewModel)
        }
        ObserveResume(lifecycleOwner, launcher, mainViewModel)
        val navigationState = rememberNavigationState(startRoute = HomeKey, topLevelRoutes = setOf(HomeKey, ActionsKey, SettingsKey))
        val navigator = remember { Navigator(navigationState) }
        val navVisible = navigationState.backStacks[navigationState.topLevelRoute]?.lastOrNull() !in setOf(AboutKey, LicensesKey)

        val darkTheme = rememberAppDarkTheme()
        UpdateSystemBarAppearance(darkTheme)

        AppTheme(darkTheme = darkTheme) {
            if (!mainViewModel.isAuthenticated && YukiSettings.biometricLogin) {
                Box(Modifier.fillMaxSize())
            } else {
                MainScaffold(
                    navigationState = navigationState,
                    navigator = navigator,
                    navVisible = navVisible,
                    mainViewModel = mainViewModel,
                )
                OwnerRemoveDialog(
                    visible = mainViewModel.ownerRemoveDialogVisible,
                    onVisibilityChange = { mainViewModel.ownerRemoveDialogVisible = it },
                )
            }
            BiometricUnavailableDialog(
                visible = mainViewModel.biometricUnavailableVisible,
                onDismiss = {
                    mainViewModel.biometricUnavailableVisible = false
                    finishAndRemoveTask()
                },
                onOpenSettings = {
                    mainViewModel.biometricUnavailableVisible = false
                    openBiometricSettings()
                },
            )
        }
    }

    @Composable
    private fun ObserveResume(
        lifecycleOwner: androidx.lifecycle.LifecycleOwner,
        launcher: androidx.biometric.AuthenticationResultLauncher?,
        mainViewModel: MainViewModel,
    ) {
        DisposableEffect(lifecycleOwner) {
            val observer =
                LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        authenticateIfNeeded(launcher, mainViewModel)
                    }
                }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
    }

    @Composable
    private fun MainScaffold(
        navigationState: NavigationState,
        navigator: Navigator,
        navVisible: Boolean,
        mainViewModel: MainViewModel,
    ) {
        val state = rememberNavigationSuiteScaffoldState()
        LaunchedEffect(navVisible) {
            if (navVisible) state.show() else state.hide()
        }
        NavigationSuiteScaffold(
            navigationItems = {
                NavigationSuiteItem(
                    selected = navigationState.topLevelRoute == HomeKey,
                    onClick = { navigator.navigate(HomeKey) },
                    icon = { Icon(imageVector = AcUnit, contentDescription = null) },
                    label = { Text(stringResource(R.string.title_home)) },
                )
                NavigationSuiteItem(
                    selected = navigationState.topLevelRoute == ActionsKey,
                    onClick = { navigator.navigate(ActionsKey) },
                    icon = { Icon(imageVector = AccountTree, contentDescription = null) },
                    label = { Text(stringResource(R.string.title_actions)) },
                )
                NavigationSuiteItem(
                    selected = navigationState.topLevelRoute == SettingsKey,
                    onClick = { navigator.navigate(SettingsKey) },
                    icon = {
                        Icon(
                            imageVector = if (navigationState.topLevelRoute == SettingsKey) SettingsIcon else SettingsOutline,
                            contentDescription = null,
                        )
                    },
                    label = { Text(stringResource(R.string.title_settings)) },
                )
            },
            state = state,
            content = { AppNavHost(navigationState, navigator, mainViewModel) },
        )
    }

    @OptIn(ExperimentalMaterial3AdaptiveApi::class)
    @Composable
    private fun AppNavHost(
        navigationState: NavigationState,
        navigator: Navigator,
        mainViewModel: MainViewModel,
    ) {
        Box(Modifier.fillMaxSize()) {
            val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
            val directive =
                remember(windowAdaptiveInfo) {
                    calculatePaneScaffoldDirective(windowAdaptiveInfo)
                        .copy(horizontalPartitionSpacerSize = 0.dp)
                }
            val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(directive = directive)
            val entryProvider =
                entryProvider<NavKey> {
                    entry<HomeKey> { HomeRoute(navigator = navigator) }
                    entry<ActionsKey> { ActionsRoute() }
                    entry<AppsKey> { AppsRoute(appsUi, mainViewModel) }
                    entry<SettingsKey>(
                        metadata =
                            ListDetailSceneStrategy.listPane(
                                detailPlaceholder = {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = androidx.compose.ui.Alignment.Center,
                                    ) {
                                        Text(text = "Select a setting")
                                    }
                                },
                            ),
                    ) { SettingsRoute(navigator) }
                    entry<SettingsSearchKey> { SettingsSearchRoute(navigator) }
                    entry<GeneralKey>(metadata = ListDetailSceneStrategy.detailPane()) { GeneralRoute(navigator) }
                    entry<AppearanceKey>(metadata = ListDetailSceneStrategy.detailPane()) { AppearanceRoute(navigator) }
                    entry<ThemeKey>(metadata = ListDetailSceneStrategy.detailPane()) { ThemeRoute(navigator) }
                    entry<FontsKey>(metadata = ListDetailSceneStrategy.detailPane()) { FontsRoute(navigator) }
                    entry<SecurityKey>(metadata = ListDetailSceneStrategy.detailPane()) { SecurityRoute(navigator) }
                    entry<PrivacyKey>(metadata = ListDetailSceneStrategy.detailPane()) { PrivacyRoute(navigator) }
                    entry<DataKey>(metadata = ListDetailSceneStrategy.detailPane()) { DataRoute() }
                    entry<AdvancedKey>(metadata = ListDetailSceneStrategy.detailPane()) { AdvancedRoute(navigator) }
                    entry<AutomationKey>(metadata = ListDetailSceneStrategy.detailPane()) { AutomationRoute(navigator) }
                    entry<DeveloperKey>(metadata = ListDetailSceneStrategy.detailPane()) { DeveloperRoute(navigator) }
                    entry<AboutKey>(metadata = ListDetailSceneStrategy.detailPane()) { AboutRoute(navigator = navigator) }
                    entry<LicensesKey> { LicensesRoute() }
                }
            NavDisplay(
                entries = navigationState.toEntries(entryProvider),
                onBack = { navigator.goBack() },
                sceneStrategies = listOf(listDetailStrategy),
            )
        }
    }

    override fun onResume() {
        super.onResume()
    }

    private fun authenticateIfNeeded(
        launcher: androidx.biometric.AuthenticationResultLauncher?,
        mainViewModel: MainViewModel,
    ) {
        if (mainViewModel.isAuthenticated || mainViewModel.isPromptShowing || !YukiSettings.biometricLogin) return

        val l = launcher ?: return

        val biometricManager = BiometricManager.from(this)
        val strongResult = biometricManager.canAuthenticate(BIOMETRIC_STRONG)
        val deviceCredentialResult = biometricManager.canAuthenticate(DEVICE_CREDENTIAL)

        if (BiometricGate.shouldAuthenticate(YukiSettings.biometricLogin, strongResult, deviceCredentialResult)) {
            mainViewModel.isPromptShowing = true
            val allowedAuthenticators = BiometricGate.allowedAuthenticators(strongResult, deviceCredentialResult)
            val useDeviceCredential = allowedAuthenticators and DEVICE_CREDENTIAL != 0
            val request =
                if (useDeviceCredential) {
                    biometricRequest(
                        title = getString(R.string.action_biometric),
                        AuthenticationRequest.Biometric.Fallback.DeviceCredential,
                    ) {
                        setSubtitle(getString(R.string.msg_biometric))
                    }
                } else {
                    biometricRequest(
                        title = getString(R.string.action_biometric),
                    ) {
                        setSubtitle(getString(R.string.msg_biometric))
                    }
                }
            l.launch(request)
        } else {
            showBiometricUnavailableDialog(mainViewModel)
        }
    }

    private fun showBiometricUnavailableDialog(mainViewModel: MainViewModel) {
        mainViewModel.isPromptShowing = false
        if (mainViewModel.biometricUnavailableVisible) return
        mainViewModel.biometricUnavailableVisible = true
    }

    private fun openBiometricSettings() {
        val intent =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                Intent(Settings.ACTION_BIOMETRIC_ENROLL).takeIf { it.resolveActivity(packageManager) != null }
            } else {
                null
            } ?: Intent(Settings.ACTION_SECURITY_SETTINGS)
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            UI.showToast(getString(R.string.msg_biometric_settings_not_found))
            finishAndRemoveTask()
        }
    }
}

@Composable
private fun UpdateSystemBarAppearance(darkTheme: Boolean) {
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }
}

@Composable
private fun BiometricUnavailableDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    if (!visible) return
    ComposeAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.title_biometric_unavailable)) },
        text = { Text(text = stringResource(R.string.msg_biometric_unavailable)) },
        confirmButton = {
            TextButton(onClick = onOpenSettings) {
                Text(text = stringResource(R.string.action_biometric_settings))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun OwnerRemoveDialog(
    visible: Boolean,
    onVisibilityChange: (Boolean) -> Unit,
) {
    if (!visible) return
    ComposeAlertDialog(
        onDismissRequest = { onVisibilityChange(false) },
        title = { Text(text = stringResource(R.string.title_remove_owner)) },
        text = { Text(text = stringResource(R.string.msg_remove_owner)) },
        confirmButton = {
            TextButton(onClick = {
                DevicePolicy.setOrganizationName()
                DevicePolicy.removeDeviceOwner()
                onVisibilityChange(false)
            }) {
                Text(text = stringResource(R.string.action_continue))
            }
        },
        dismissButton = {
            TextButton(onClick = { onVisibilityChange(false) }) {
                Text(text = stringResource(android.R.string.cancel))
            }
        },
    )
}
