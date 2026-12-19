package com.aistra.hail.ui.settings

import android.Manifest.permission.CHANGE_COMPONENT_ENABLED_STATE
import android.content.pm.PackageManager
import androidx.compose.runtime.MutableState
import androidx.core.content.ContextCompat
import com.aistra.hail.HailApp.Companion.app
import com.aistra.hail.R
import com.aistra.hail.app.HailData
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
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import rikka.shizuku.Shizuku

internal fun handleWorkingModeChange(
    rememberState: MutableState<String>,
    mode: String,
    ctx: WorkingModeContext,
): Boolean =
    when {
        mode.startsWith(HailData.OWNER) -> handleOwnerMode(ctx)
        mode.startsWith(HailData.DHIZUKU) -> handleDhizukuMode(rememberState, mode, ctx)
        mode.startsWith(HailData.SU) -> handleSuMode()
        mode == HailData.MODE_JAILBREAK_DISABLE -> handleJailbreakMode(ctx)
        mode.startsWith(HailData.SHIZUKU) -> handleShizukuMode(rememberState, mode, ctx)
        mode.startsWith(HailData.ISLAND) -> handleIslandMode(mode, ctx)
        mode.startsWith(HailData.PRIVAPP) -> handlePrivAppMode()
        else -> true
    }

private fun handleOwnerMode(ctx: WorkingModeContext): Boolean =
    if (HPolicy.isDeviceOwnerActive) {
        true
    } else {
        ctx.onShowDeviceOwnerDialog()
        false
    }

private fun handleDhizukuMode(
    rememberState: MutableState<String>,
    mode: String,
    ctx: WorkingModeContext,
): Boolean =
    runCatching {
        Dhizuku.init(app)
        if (Dhizuku.isPermissionGranted()) {
            true
        } else {
            ctx.scope.launch {
                val result =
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
                if (result) {
                    rememberState.value = mode
                    if (HTarget.O) HDhizuku.setDelegatedScopes()
                }
            }
            false
        }
    }.getOrElse {
        HLog.e(it)
        HUI.showToast(R.string.permission_denied)
        false
    }

private fun handleSuMode(): Boolean =
    if (HShell.checkSU) {
        true
    } else {
        HUI.showToast(R.string.permission_denied)
        false
    }

private fun handleJailbreakMode(ctx: WorkingModeContext): Boolean {
    val granted =
        ContextCompat.checkSelfPermission(ctx.context, CHANGE_COMPONENT_ENABLED_STATE) ==
            PackageManager.PERMISSION_GRANTED ||
            HShell.grantPermission(ctx.context.packageName, CHANGE_COMPONENT_ENABLED_STATE)
    if (!granted) {
        HUI.showToast(R.string.permission_denied)
    }
    return granted
}

private fun handleShizukuMode(
    rememberState: MutableState<String>,
    mode: String,
    ctx: WorkingModeContext,
): Boolean =
    runCatching {
        when {
            Shizuku.isPreV11() -> {
                error("unsupported shizuku version")
            }

            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED -> {
                true
            }

            Shizuku.shouldShowRequestPermissionRationale() -> {
                HUI.showToast(R.string.permission_denied)
                false
            }

            else -> {
                ctx.scope.launch {
                    val result =
                        callbackFlow {
                            val shizukuRequestCode = 0
                            val listener =
                                Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
                                    if (requestCode != shizukuRequestCode) return@OnRequestPermissionResultListener
                                    trySendBlocking(grantResult == PackageManager.PERMISSION_GRANTED)
                                }
                            Shizuku.addRequestPermissionResultListener(listener)
                            Shizuku.requestPermission(shizukuRequestCode)
                            awaitClose {
                                Shizuku.removeRequestPermissionResultListener(listener)
                            }
                        }.first()
                    if (result) rememberState.value = mode
                }
                false
            }
        }
    }.getOrElse {
        HLog.e(it)
        HUI.showToast(R.string.shizuku_missing)
        false
    }

private fun handleIslandMode(
    mode: String,
    ctx: WorkingModeContext,
): Boolean =
    runCatching {
        when {
            mode == HailData.MODE_ISLAND_HIDE && HIsland.freezePermissionGranted() -> {
                true
            }

            mode == HailData.MODE_ISLAND_SUSPEND && HIsland.suspendPermissionGranted() -> {
                true
            }

            else -> {
                ctx.scope.launch {
                    ctx.requestPermissionLauncher.launch(
                        if (mode == HailData.MODE_ISLAND_HIDE) {
                            HIsland.PERMISSION_FREEZE_PACKAGE
                        } else {
                            HIsland.PERMISSION_SUSPEND_PACKAGE
                        },
                    )
                }
                false
            }
        }
    }.getOrElse {
        HLog.e(it)
        HUI.showToast(R.string.permission_denied)
        false
    }.also {
        if (it) {
            HIsland.checkOwnerApp()
        }
    }

private fun handlePrivAppMode(): Boolean =
    if (HPackages.isPrivilegedApp(app.packageName)) {
        true
    } else {
        HUI.showToast(R.string.permission_denied)
        false
    }
