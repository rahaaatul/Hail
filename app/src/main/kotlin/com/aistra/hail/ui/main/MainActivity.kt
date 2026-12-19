package com.aistra.hail.ui.main

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.core.view.WindowCompat
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavOptions
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aistra.hail.HailApp
import com.aistra.hail.R
import com.aistra.hail.app.BiometricGate
import com.aistra.hail.app.HailSettings
import com.aistra.hail.ui.about.AboutRoute
import com.aistra.hail.ui.actions.ActionsRoute
import com.aistra.hail.ui.actions.ActionsUiState
import com.aistra.hail.ui.apps.AppsRoute
import com.aistra.hail.ui.apps.AppsUiState
import com.aistra.hail.ui.home.HomeRoute
import com.aistra.hail.ui.icons.AcUnit
import com.aistra.hail.ui.icons.AccountTree
import com.aistra.hail.ui.icons.SettingsOutline
import com.aistra.hail.ui.settings.DataRoute
import com.aistra.hail.ui.settings.SettingsRoute
import com.aistra.hail.ui.theme.AppTheme
import com.aistra.hail.ui.theme.rememberAppDarkTheme
import com.aistra.hail.utils.HPolicy
import com.aistra.hail.utils.HUI
import androidx.compose.material3.AlertDialog as ComposeAlertDialog
import com.aistra.hail.ui.icons.Settings as SettingsIcon

class MainActivity : ComponentActivity() {
    var navController: NavController? = null
    private var authLauncher: androidx.biometric.AuthenticationResultLauncher? = null

    private var isAuthenticated by mutableStateOf(false)
    private var isPromptShowing by mutableStateOf(false)
    private var biometricUnavailableVisible by mutableStateOf(false)

    val actionsUi = ActionsUiState()
    val appsUi = AppsUiState()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent { AppContent() }
        HailApp.app.syncRootShell()
    }

    @Composable
    private fun AppContent() {
        val launcher =
            rememberAuthenticationLauncher { result ->
                isPromptShowing = false
                when (result) {
                    is AuthenticationResult.Success -> {
                        isAuthenticated = true
                    }

                    is AuthenticationResult.Error -> {
                        HUI.showToast(result.errString)
                        finishAndRemoveTask()
                    }

                    is AuthenticationResult.CustomFallbackSelected -> {
                        finishAndRemoveTask()
                    }
                }
            }
        authLauncher = launcher
        LaunchedEffect(Unit) {
            authenticateIfNeeded()
        }
        val isLandscape =
            LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
        val nc = rememberNavController()
        SideEffect { navController = nc }
        val backStackEntry by nc.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val navVisible = currentRoute != "nav_about"

        val darkTheme = rememberAppDarkTheme()
        UpdateSystemBarAppearance(darkTheme)

        AppTheme(darkTheme = darkTheme) {
            if (!isAuthenticated && HailSettings.biometricLogin) {
                Box(Modifier.fillMaxSize())
            } else {
                MainScaffold(
                    nc = nc,
                    currentRoute = currentRoute,
                    isLandscape = isLandscape,
                    navVisible = navVisible,
                )
                OwnerRemoveDialog(
                    visible = ownerRemoveDialogVisible,
                    onVisibilityChange = { ownerRemoveDialogVisible = it },
                )
            }
            BiometricUnavailableDialog(
                visible = biometricUnavailableVisible,
                onDismiss = {
                    biometricUnavailableVisible = false
                    finishAndRemoveTask()
                },
                onOpenSettings = {
                    biometricUnavailableVisible = false
                    openBiometricSettings()
                },
            )
        }
    }

    @Composable
    private fun MainScaffold(
        nc: NavHostController,
        currentRoute: String?,
        isLandscape: Boolean,
        navVisible: Boolean,
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!isLandscape && navVisible) {
                    BottomNavigationBar(nc, currentRoute)
                }
            },
        ) { padding ->
            Row(Modifier.fillMaxSize().padding(padding)) {
                if (isLandscape && navVisible) {
                    NavRail(nc, currentRoute)
                }
                AppNavHost(nc)
            }
        }
    }

    @Composable
    private fun AppNavHost(nc: NavHostController) {
        Box(Modifier.fillMaxSize()) {
            NavHost(navController = nc, startDestination = "nav_home") {
                composable("nav_home") { HomeRoute(navController = nc) }
                composable("nav_actions") { ActionsRoute() }
                composable("nav_apps") { AppsRoute() }
                composable("nav_settings") { SettingsRoute() }
                composable("nav_data") { DataRoute() }
                composable("nav_about") { AboutRoute() }
            }
        }
    }

    @Composable
    private fun BottomNavigationBar(
        nc: NavController,
        currentRoute: String?,
    ) {
        ShortNavigationBar {
            ShortNavigationBarItem(
                selected = currentRoute == "nav_home",
                onClick = { navigateTo(nc, "nav_home") },
                icon = { Icon(imageVector = AcUnit, contentDescription = null) },
                label = { Text(stringResource(R.string.title_home)) },
            )
            ShortNavigationBarItem(
                selected = currentRoute == "nav_actions",
                onClick = { navigateTo(nc, "nav_actions") },
                icon = { Icon(imageVector = AccountTree, contentDescription = null) },
                label = { Text(stringResource(R.string.title_actions)) },
            )
            ShortNavigationBarItem(
                selected = currentRoute == "nav_settings" || currentRoute == "nav_data",
                onClick = { navigateTo(nc, "nav_settings") },
                icon = { Icon(imageVector = if (currentRoute == "nav_settings" || currentRoute == "nav_data") SettingsIcon else SettingsOutline, contentDescription = null) },
                label = { Text(stringResource(R.string.title_settings)) },
            )
        }
    }

    @Composable
    private fun NavRail(
        nc: NavController,
        currentRoute: String?,
    ) {
        WideNavigationRail(state = rememberWideNavigationRailState()) {
            WideNavigationRailItem(
                selected = currentRoute == "nav_home",
                onClick = { navigateTo(nc, "nav_home") },
                icon = { Icon(imageVector = AcUnit, contentDescription = null) },
                label = { Text(stringResource(R.string.title_home)) },
                railExpanded = false,
            )
            WideNavigationRailItem(
                selected = currentRoute == "nav_actions",
                onClick = { navigateTo(nc, "nav_actions") },
                icon = { Icon(imageVector = AccountTree, contentDescription = null) },
                label = { Text(stringResource(R.string.title_actions)) },
                railExpanded = false,
            )
            WideNavigationRailItem(
                selected = currentRoute == "nav_settings" || currentRoute == "nav_data",
                onClick = { navigateTo(nc, "nav_settings") },
                icon = { Icon(imageVector = if (currentRoute == "nav_settings" || currentRoute == "nav_data") SettingsIcon else SettingsOutline, contentDescription = null) },
                label = { Text(stringResource(R.string.title_settings)) },
                railExpanded = false,
            )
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
        authenticateIfNeeded()
    }

    private fun authenticateIfNeeded() {
        if (isAuthenticated || isPromptShowing || !HailSettings.biometricLogin) return

        val launcher = authLauncher ?: return

        val biometricManager = BiometricManager.from(this)
        val strongResult = biometricManager.canAuthenticate(BIOMETRIC_STRONG)
        val deviceCredentialResult = biometricManager.canAuthenticate(DEVICE_CREDENTIAL)

        if (BiometricGate.shouldAuthenticate(HailSettings.biometricLogin, strongResult, deviceCredentialResult)) {
            isPromptShowing = true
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
            launcher.launch(request)
        } else {
            showBiometricUnavailableDialog()
        }
    }

    private fun showBiometricUnavailableDialog() {
        isPromptShowing = false
        if (biometricUnavailableVisible) return
        biometricUnavailableVisible = true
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
            HUI.showToast(getString(R.string.msg_biometric_settings_not_found))
            finishAndRemoveTask()
        }
    }

    var ownerRemoveDialogVisible by mutableStateOf(false)

    fun ownerRemoveDialog() {
        ownerRemoveDialogVisible = true
    }
}

@Composable
private fun UpdateSystemBarAppearance(darkTheme: Boolean) {
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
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
                HPolicy.setOrganizationName()
                HPolicy.removeDeviceOwner()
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
