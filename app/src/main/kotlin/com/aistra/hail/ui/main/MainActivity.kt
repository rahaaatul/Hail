package com.aistra.hail.ui.main

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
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
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.fragment.compose.AndroidFragment
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.aistra.hail.HailApp
import com.aistra.hail.R
import com.aistra.hail.app.BiometricGate
import com.aistra.hail.app.HailSettings
import com.aistra.hail.ui.actions.ActionsUiState
import com.aistra.hail.utils.HPolicy
import com.aistra.hail.utils.HUI
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity :
    AppCompatActivity(),
    NavController.OnDestinationChangedListener {
    private var navController: NavController? = null
    private var authLauncher: androidx.biometric.AuthenticationResultLauncher? = null

    private var isAuthenticated by mutableStateOf(false)
    private var isPromptShowing by mutableStateOf(false)
    private var biometricUnavailableDialog: AlertDialog? = null
    private var currentDestinationId by mutableStateOf(0)

    val actionsUi = ActionsUiState()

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
        val navVisible = currentDestinationId != R.id.nav_about
        if (!isAuthenticated && HailSettings.biometricLogin) {
            Box(Modifier.fillMaxSize())
            return
        }
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!isLandscape && navVisible) {
                    BottomNavigationBar()
                }
            },
        ) { padding ->
            Row(Modifier.fillMaxSize().padding(padding)) {
                if (isLandscape && navVisible) {
                    NavRail()
                }
                Box(Modifier.fillMaxSize()) {
                    AndroidFragment<NavHostFragment>(
                        modifier = Modifier.fillMaxSize(),
                        onUpdate = { fragment ->
                            if (navController == null) {
                                navController = fragment.navController
                                setupNavigation(fragment.navController)
                            }
                        },
                    )
                }
            }
        }
    }

    @Composable
    private fun BottomNavigationBar() {
        NavigationBar {
            NavigationBarItem(
                selected = currentDestinationId == R.id.nav_home,
                onClick = { navigateTo(R.id.nav_home) },
                icon = { Icon(painterResource(R.drawable.ic_round_frozen), contentDescription = null) },
                label = { Text(stringResource(R.string.title_home)) },
            )
            NavigationBarItem(
                selected = currentDestinationId == R.id.nav_actions,
                onClick = { navigateTo(R.id.nav_actions) },
                icon = { Icon(painterResource(R.drawable.ic_round_action_flow), contentDescription = null) },
                label = { Text(stringResource(R.string.title_actions)) },
            )
            NavigationBarItem(
                selected = currentDestinationId == R.id.nav_settings || currentDestinationId == R.id.nav_data,
                onClick = { navigateTo(R.id.nav_settings) },
                icon = { Icon(painterResource(R.drawable.ic_settings_selector), contentDescription = null) },
                label = { Text(stringResource(R.string.title_settings)) },
            )
        }
    }

    @Composable
    private fun NavRail() {
        NavigationRail {
            NavigationRailItem(
                selected = currentDestinationId == R.id.nav_home,
                onClick = { navigateTo(R.id.nav_home) },
                icon = { Icon(painterResource(R.drawable.ic_round_frozen), contentDescription = null) },
                label = { Text(stringResource(R.string.title_home)) },
            )
            NavigationRailItem(
                selected = currentDestinationId == R.id.nav_actions,
                onClick = { navigateTo(R.id.nav_actions) },
                icon = { Icon(painterResource(R.drawable.ic_round_action_flow), contentDescription = null) },
                label = { Text(stringResource(R.string.title_actions)) },
            )
            NavigationRailItem(
                selected = currentDestinationId == R.id.nav_settings || currentDestinationId == R.id.nav_data,
                onClick = { navigateTo(R.id.nav_settings) },
                icon = { Icon(painterResource(R.drawable.ic_settings_selector), contentDescription = null) },
                label = { Text(stringResource(R.string.title_settings)) },
            )
        }
    }

    private fun navigateTo(destId: Int) {
        val nc = navController ?: return
        if (destId == R.id.nav_settings) {
            nc.navigate(
                destId,
                null,
                NavOptions.Builder().setPopUpTo(R.id.nav_settings, true).build(),
                null,
            )
        } else {
            nc.navigate(destId)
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
                        setDescription(getString(R.string.msg_biometric_prompt))
                    }
                } else {
                    biometricRequest(
                        title = getString(R.string.action_biometric),
                    ) {
                        setSubtitle(getString(R.string.msg_biometric))
                        setDescription(getString(R.string.msg_biometric_prompt))
                    }
                }
            launcher.launch(request)
        } else {
            showBiometricUnavailableDialog()
        }
    }

    private fun showBiometricUnavailableDialog() {
        isPromptShowing = false
        if (biometricUnavailableDialog?.isShowing == true) return
        biometricUnavailableDialog =
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.title_biometric_unavailable)
                .setMessage(R.string.msg_biometric_unavailable)
                .setPositiveButton(R.string.action_biometric_settings) { _, _ -> openBiometricSettings() }
                .setNegativeButton(R.string.action_cancel) { _, _ -> finishAndRemoveTask() }
                .setOnCancelListener { finishAndRemoveTask() }
                .show()
    }

    private fun openBiometricSettings() {
        biometricUnavailableDialog?.dismiss()
        biometricUnavailableDialog = null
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

    private fun setupNavigation(navController: NavController) {
        this.navController = navController
        navController.addOnDestinationChangedListener(this@MainActivity)
    }

    fun ownerRemoveDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.title_remove_owner)
            .setMessage(R.string.msg_remove_owner)
            .setPositiveButton(R.string.action_continue) { _, _ ->
                HPolicy.setOrganizationName()
                HPolicy.removeDeviceOwner()
            }.setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    override fun onDestinationChanged(
        controller: NavController,
        destination: NavDestination,
        arguments: Bundle?,
    ) {
        currentDestinationId = destination.id
    }
}
