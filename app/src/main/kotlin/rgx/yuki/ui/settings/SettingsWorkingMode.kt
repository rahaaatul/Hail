package rgx.yuki.ui.settings

import android.Manifest.permission.CHANGE_COMPONENT_ENABLED_STATE
import android.content.pm.PackageManager
import androidx.compose.runtime.MutableState
import androidx.core.content.ContextCompat
import com.rosan.dhizuku.api.Dhizuku
import com.rosan.dhizuku.api.DhizukuRequestPermissionListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import rgx.yuki.R
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiData
import rgx.yuki.utils.Dhizuku
import rgx.yuki.utils.Island
import rgx.yuki.utils.Log
import rgx.yuki.utils.Packages
import rgx.yuki.utils.Policy
import rgx.yuki.utils.Shell
import rgx.yuki.utils.Target
import rgx.yuki.utils.UI
import rikka.shizuku.Shizuku

internal fun handleWorkingModeChange(
    rememberState: MutableState<String>,
    mode: String,
    ctx: WorkingModeContext,
): Boolean =
    when {
        mode.startsWith(YukiData.OWNER) -> handleOwnerMode(ctx)
        mode.startsWith(YukiData.DHIZUKU) -> handleDhizukuMode(rememberState, mode, ctx)
        mode.startsWith(YukiData.SU) -> handleSuMode()
        mode == YukiData.MODE_JAILBREAK_DISABLE -> handleJailbreakMode(ctx)
        mode.startsWith(YukiData.SHIZUKU) -> handleShizukuMode(rememberState, mode, ctx)
        mode.startsWith(YukiData.ISLAND) -> handleIslandMode(mode, ctx)
        mode.startsWith(YukiData.PRIVAPP) -> handlePrivAppMode()
        else -> true
    }

private fun handleOwnerMode(ctx: WorkingModeContext): Boolean =
    if (Policy.isDeviceOwnerActive) {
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
                    if (Target.O) Dhizuku.setDelegatedScopes()
                }
            }
            false
        }
    }.getOrElse {
        Log.e(it)
        UI.showToast(R.string.permission_denied)
        false
    }

private fun handleSuMode(): Boolean =
    if (Shell.checkSU) {
        true
    } else {
        UI.showToast(R.string.permission_denied)
        false
    }

private fun handleJailbreakMode(ctx: WorkingModeContext): Boolean {
    val granted =
        ContextCompat.checkSelfPermission(ctx.context, CHANGE_COMPONENT_ENABLED_STATE) ==
            PackageManager.PERMISSION_GRANTED ||
            Shell.grantPermission(ctx.context.packageName, CHANGE_COMPONENT_ENABLED_STATE)
    if (!granted) {
        UI.showToast(R.string.permission_denied)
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
                UI.showToast(R.string.permission_denied)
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
        Log.e(it)
        UI.showToast(R.string.shizuku_missing)
        false
    }

private fun handleIslandMode(
    mode: String,
    ctx: WorkingModeContext,
): Boolean =
    runCatching {
        when {
            mode == YukiData.MODE_ISLAND_HIDE && Island.freezePermissionGranted() -> {
                true
            }

            mode == YukiData.MODE_ISLAND_SUSPEND && Island.suspendPermissionGranted() -> {
                true
            }

            else -> {
                ctx.scope.launch {
                    ctx.requestPermissionLauncher.launch(
                        if (mode == YukiData.MODE_ISLAND_HIDE) {
                            Island.PERMISSION_FREEZE_PACKAGE
                        } else {
                            Island.PERMISSION_SUSPEND_PACKAGE
                        },
                    )
                }
                false
            }
        }
    }.getOrElse {
        Log.e(it)
        UI.showToast(R.string.permission_denied)
        false
    }.also {
        if (it) {
            Island.checkOwnerApp()
        }
    }

private fun handlePrivAppMode(): Boolean =
    if (Packages.isPrivilegedApp(app.packageName)) {
        true
    } else {
        UI.showToast(R.string.permission_denied)
        false
    }
