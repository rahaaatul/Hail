package com.aistra.hail.utils

import android.Manifest.permission.CHANGE_COMPONENT_ENABLED_STATE
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.aistra.hail.HailApp.Companion.app
import com.aistra.hail.R
import com.aistra.hail.app.FreezeConfiguration
import com.aistra.hail.app.FreezeMode
import com.aistra.hail.app.FreezeProvider
import com.aistra.hail.utils.HDhizuku
import com.aistra.hail.utils.HIsland
import com.aistra.hail.utils.HLog
import com.aistra.hail.utils.HPackages
import com.aistra.hail.utils.HPolicy
import com.aistra.hail.utils.HShell
import com.aistra.hail.utils.HTarget
import com.aistra.hail.utils.HUI
import com.rosan.dhizuku.api.Dhizuku
import com.rosan.dhizuku.api.DhizukuRequestPermissionListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import rikka.shizuku.Shizuku

/**
 * The readiness of a freeze provider: whether it can freeze apps without further setup or
 * permission grants.
 *
 * Extracted from [com.aistra.hail.ui.settings.SettingsFragment] so the root settings screen and
 * the General screen share one implementation.
 */
internal enum class FreezeProviderReadiness {
    READY,
    PERMISSION_REQUIRED,
    SETUP_REQUIRED,
    UNAVAILABLE,
}

/**
 * Providers that require a permission grant before they can freeze apps. Used by callers that
 * need to know whether a provider is immediately usable or requires user action first.
 */
internal object FreezeReadiness {
    val permissionRequiredProviders: Set<FreezeProvider> =
        setOf(
            FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER,
            FreezeProvider.DHIZUKU,
            FreezeProvider.SHIZUKU,
            FreezeProvider.ISLAND,
        )
}

/**
 * Returns the readiness of [configuration]'s provider. Covers root shell, Shizuku, root package
 * manager, Dhizuku, Device Owner, Island and privileged app.
 */
internal fun freezeProviderReadiness(configuration: FreezeConfiguration): FreezeProviderReadiness =
    when (configuration.provider) {
        FreezeProvider.ROOT_SHELL -> rootShellReadiness()
        FreezeProvider.SHIZUKU -> shizukuReadiness()
        FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER -> rootPackageManagerReadiness()
        FreezeProvider.DHIZUKU -> dhizukuReadiness()
        FreezeProvider.DEVICE_OWNER -> ownerReadiness()
        FreezeProvider.ISLAND -> islandReadiness(configuration)
        FreezeProvider.PRIVILEGED_APP -> privilegedAppReadiness()
    }

private fun rootShellReadiness(): FreezeProviderReadiness = if (HShell.checkSU) FreezeProviderReadiness.READY else FreezeProviderReadiness.UNAVAILABLE

private fun shizukuReadiness(): FreezeProviderReadiness =
    when {
        Shizuku.isPreV11() || !Shizuku.pingBinder() -> FreezeProviderReadiness.UNAVAILABLE
        Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED -> FreezeProviderReadiness.READY
        else -> FreezeProviderReadiness.PERMISSION_REQUIRED
    }

private fun rootPackageManagerReadiness(): FreezeProviderReadiness =
    when {
        ContextCompat.checkSelfPermission(app, CHANGE_COMPONENT_ENABLED_STATE) == PackageManager.PERMISSION_GRANTED -> FreezeProviderReadiness.READY
        HShell.checkSU -> FreezeProviderReadiness.PERMISSION_REQUIRED
        else -> FreezeProviderReadiness.UNAVAILABLE
    }

private fun dhizukuReadiness(): FreezeProviderReadiness =
    runCatching {
        when {
            !Dhizuku.init(app) -> FreezeProviderReadiness.UNAVAILABLE
            Dhizuku.isPermissionGranted() -> FreezeProviderReadiness.READY
            else -> FreezeProviderReadiness.PERMISSION_REQUIRED
        }
    }.getOrElse {
        HLog.e(it)
        FreezeProviderReadiness.UNAVAILABLE
    }

private fun ownerReadiness(): FreezeProviderReadiness = if (HPolicy.isDeviceOwnerActive) FreezeProviderReadiness.READY else FreezeProviderReadiness.SETUP_REQUIRED

private fun islandReadiness(configuration: FreezeConfiguration): FreezeProviderReadiness =
    when {
        !HIsland.isOwnerAppActive -> FreezeProviderReadiness.SETUP_REQUIRED
        configuration.mode == FreezeMode.HIDE && HIsland.freezePermissionGranted() -> FreezeProviderReadiness.READY
        configuration.mode == FreezeMode.SUSPEND && HIsland.suspendPermissionGranted() -> FreezeProviderReadiness.READY
        else -> FreezeProviderReadiness.PERMISSION_REQUIRED
    }

private fun privilegedAppReadiness(): FreezeProviderReadiness = if (HPackages.isPrivilegedApp(app.packageName)) FreezeProviderReadiness.READY else FreezeProviderReadiness.UNAVAILABLE

/**
 * Requests the permission required by [configuration]'s provider, then invokes [onReady] when
 * granted. Returns false (the result is delivered asynchronously via [onReady]).
 *
 * [scope] is the coroutine scope used for asynchronous permission flows (Dhizuku, Shizuku).
 * [onIslandPermissionRequest] is called by the caller to launch the Island permission request and
 * remember [onReady] for the activity-result callback.
 */
internal fun requestFreezeProviderPermission(
    configuration: FreezeConfiguration,
    scope: CoroutineScope,
    onReady: () -> Unit,
    onIslandPermissionRequest: (permission: String, onReady: () -> Unit) -> Unit,
): Boolean =
    when (configuration.provider) {
        FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER -> requestRootPackageManagerPermission(onReady)
        FreezeProvider.DHIZUKU -> requestDhizukuPermission(scope, onReady)
        FreezeProvider.SHIZUKU -> requestShizukuPermission(scope, onReady)
        FreezeProvider.ISLAND -> requestIslandPermission(configuration, onReady, onIslandPermissionRequest)
        else -> false
    }

private fun requestRootPackageManagerPermission(onReady: () -> Unit): Boolean {
    if (HShell.grantPermission(app.packageName, CHANGE_COMPONENT_ENABLED_STATE)) {
        onReady()
    } else {
        HUI.showToast(R.string.permission_denied)
    }
    return false
}

private fun requestDhizukuPermission(
    scope: CoroutineScope,
    onReady: () -> Unit,
): Boolean {
    scope.launch {
        val granted =
            runCatching {
                callbackFlow {
                    Dhizuku.requestPermission(
                        object : DhizukuRequestPermissionListener() {
                            override fun onRequestPermission(grantResult: Int) {
                                trySendBlocking(grantResult == PackageManager.PERMISSION_GRANTED)
                            }
                        },
                    )
                    awaitClose()
                }.first()
            }.onFailure { HLog.e(it) }
                .getOrDefault(false)
        if (granted) {
            if (HTarget.O) HDhizuku.setDelegatedScopes()
            onReady()
        } else {
            HUI.showToast(R.string.permission_denied)
        }
    }
    return false
}

private fun requestShizukuPermission(
    scope: CoroutineScope,
    onReady: () -> Unit,
): Boolean {
    scope.launch {
        val granted =
            runCatching {
                callbackFlow {
                    val requestCode = 0
                    val listener =
                        Shizuku.OnRequestPermissionResultListener { resultCode, grantResult ->
                            if (resultCode != requestCode) return@OnRequestPermissionResultListener
                            trySendBlocking(grantResult == PackageManager.PERMISSION_GRANTED)
                        }
                    Shizuku.addRequestPermissionResultListener(listener)
                    Shizuku.requestPermission(requestCode)
                    awaitClose { Shizuku.removeRequestPermissionResultListener(listener) }
                }.first()
            }.onFailure { HLog.e(it) }
                .getOrDefault(false)
        if (granted) onReady() else HUI.showToast(R.string.permission_denied)
    }
    return false
}

private fun requestIslandPermission(
    configuration: FreezeConfiguration,
    onReady: () -> Unit,
    onRequest: (permission: String, onReady: () -> Unit) -> Unit,
): Boolean {
    onRequest(
        if (configuration.mode == FreezeMode.HIDE) {
            HIsland.PERMISSION_FREEZE_PACKAGE
        } else {
            HIsland.PERMISSION_SUSPEND_PACKAGE
        },
        onReady,
    )
    return false
}
