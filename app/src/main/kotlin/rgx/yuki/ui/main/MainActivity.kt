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
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavOptions
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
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
import rgx.yuki.ui.settings.DataRoute
import rgx.yuki.ui.settings.SettingsRoute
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
        val nc = rememberNavController()
        val backStackEntry by nc.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val navVisible = currentRoute != "nav_about" && currentRoute != "nav_licenses"

        val darkTheme = rememberAppDarkTheme()
        UpdateSystemBarAppearance(darkTheme)

        AppTheme(darkTheme = darkTheme) {
            if (!mainViewModel.isAuthenticated && YukiSettings.biometricLogin) {
                Box(Modifier.fillMaxSize())
            } else {
                MainScaffold(
                    nc = nc,
                    currentRoute = currentRoute,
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
        nc: NavHostController,
        currentRoute: String?,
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
                    selected = currentRoute == "nav_home",
                    onClick = { navigateTo(nc, "nav_home") },
                    icon = { Icon(imageVector = AcUnit, contentDescription = null) },
                    label = { Text(stringResource(R.string.title_home)) },
                )
                NavigationSuiteItem(
                    selected = currentRoute == "nav_actions",
                    onClick = { navigateTo(nc, "nav_actions") },
                    icon = { Icon(imageVector = AccountTree, contentDescription = null) },
                    label = { Text(stringResource(R.string.title_actions)) },
                )
                NavigationSuiteItem(
                    selected = currentRoute == "nav_settings" || currentRoute == "nav_data",
                    onClick = { navigateTo(nc, "nav_settings") },
                    icon = {
                        Icon(
                            imageVector = if (currentRoute == "nav_settings" || currentRoute == "nav_data") SettingsIcon else SettingsOutline,
                            contentDescription = null,
                        )
                    },
                    label = { Text(stringResource(R.string.title_settings)) },
                )
            },
            state = state,
            content = { AppNavHost(nc, mainViewModel) },
        )
    }

    @Composable
    private fun AppNavHost(
        nc: NavHostController,
        mainViewModel: MainViewModel,
    ) {
        Box(Modifier.fillMaxSize()) {
            NavHost(navController = nc, startDestination = "nav_home") {
                composable("nav_home") { HomeRoute(navController = nc) }
                composable("nav_actions") { ActionsRoute() }
                composable("nav_apps") { AppsRoute(appsUi, mainViewModel) }
                composable("nav_settings") { SettingsRoute(nc) }
                composable("nav_data") { DataRoute() }
                composable("nav_about") { AboutRoute(navController = nc) }
                composable("nav_licenses") { LicensesRoute() }
            }
        }
    }

    private fun navigateTo(
        nc: NavController,
        route: String,
    ) {
        if (route == "nav_settings") {
            nc.navigate(
                route,
                NavOptions
                    .Builder()
                    .setPopUpTo("nav_settings", true)
                    .setLaunchSingleTop(true)
                    .build(),
            )
        } else {
            nc.navigate(
                route,
                NavOptions.Builder().setLaunchSingleTop(true).build(),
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
