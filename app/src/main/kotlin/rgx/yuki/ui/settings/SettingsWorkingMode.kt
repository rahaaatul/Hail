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
import rgx.yuki.utils.DevicePolicy
import rgx.yuki.utils.DhizukuPolicy
import rgx.yuki.utils.IslandPolicy
import rgx.yuki.utils.Log
import rgx.yuki.utils.Packages
import rgx.yuki.utils.ShellPolicy
import rgx.yuki.utils.ShizukuPolicy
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
    if (DevicePolicy.isDeviceOwnerActive) {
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
                    if (Target.O) DhizukuPolicy.setDelegatedScopes()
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
    if (ShellPolicy.checkSU) {
        true
    } else {
        UI.showToast(R.string.permission_denied)
        false
    }

private fun handleJailbreakMode(ctx: WorkingModeContext): Boolean {
    val granted =
        ContextCompat.checkSelfPermission(ctx.context, CHANGE_COMPONENT_ENABLED_STATE) ==
            PackageManager.PERMISSION_GRANTED ||
            ShellPolicy.grantPermission(ctx.context.packageName, CHANGE_COMPONENT_ENABLED_STATE)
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
            ShizukuPolicy.isPreV11() -> {
                error("unsupported shizuku version")
            }

            ShizukuPolicy.checkSelfPermission() == PackageManager.PERMISSION_GRANTED -> {
                true
            }

            ShizukuPolicy.shouldShowRequestPermissionRationale() -> {
                UI.showToast(R.string.permission_denied)
                false
            }

            else -> {
                ctx.scope.launch {
                    val result =
                        callbackFlow {
                            val shizukuRequestCode = 0
                            val listener =
                                ShizukuPolicy.OnRequestPermissionResultListener { requestCode, grantResult ->
                                    if (requestCode != shizukuRequestCode) return@OnRequestPermissionResultListener
                                    trySendBlocking(grantResult == PackageManager.PERMISSION_GRANTED)
                                }
                            ShizukuPolicy.addRequestPermissionResultListener(listener)
                            ShizukuPolicy.requestPermission(shizukuRequestCode)
                            awaitClose {
                                ShizukuPolicy.removeRequestPermissionResultListener(listener)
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
            mode == YukiData.MODE_ISLAND_HIDE && IslandPolicy.freezePermissionGranted() -> {
                true
            }

            mode == YukiData.MODE_ISLAND_SUSPEND && IslandPolicy.suspendPermissionGranted() -> {
                true
            }

            else -> {
                ctx.scope.launch {
                    ctx.requestPermissionLauncher.launch(
                        if (mode == YukiData.MODE_ISLAND_HIDE) {
                            IslandPolicy.PERMISSION_FREEZE_PACKAGE
                        } else {
                            IslandPolicy.PERMISSION_SUSPEND_PACKAGE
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
            IslandPolicy.checkOwnerApp()
        }
    }

private fun handlePrivAppMode(): Boolean =
    if (Packages.isPrivilegedApp(app.packageName)) {
        true
    } else {
        UI.showToast(R.string.permission_denied)
        false
    }
