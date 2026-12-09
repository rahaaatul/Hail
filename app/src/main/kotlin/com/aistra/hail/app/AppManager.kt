package com.aistra.hail.app

import android.content.Intent
import com.aistra.hail.BuildConfig
import com.aistra.hail.utils.AppMetaCache
import com.aistra.hail.utils.HDhizuku
import com.aistra.hail.utils.HPackages
import com.aistra.hail.utils.HPolicy
import com.aistra.hail.utils.HShell
import com.aistra.hail.utils.HShizuku
import com.aistra.hail.utils.HUI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AppManager {
    private val freezeProvider: FreezeProvider?
        get() = HailSettings.freezeConfiguration?.provider

    val lockScreen: Boolean
        get() =
            when (freezeProvider) {
                FreezeProvider.DEVICE_OWNER -> HPolicy.lockScreen
                FreezeProvider.DHIZUKU -> HDhizuku.lockScreen
                FreezeProvider.ROOT_SHELL, FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER -> HShell.lockScreen
                FreezeProvider.SHIZUKU -> HShizuku.lockScreen
                else -> false
            }

    fun isAppFrozen(packageName: String): Boolean =
        when (HailSettings.freezeConfiguration?.mode) {
            FreezeMode.FORCE_STOP -> {
                HPackages.isAppStopped(packageName)
            }

            FreezeMode.DISABLE -> {
                HPackages.isAppDisabled(packageName)
            }

            FreezeMode.HIDE -> {
                HPackages.isAppHidden(packageName)
            }

            FreezeMode.SUSPEND -> {
                HPackages.isAppSuspended(packageName)
            }

            null -> {
                HPackages.isAppDisabled(packageName) ||
                    HPackages.isAppHidden(packageName) ||
                    HPackages.isAppSuspended(packageName)
            }
        }

    internal fun batchFreeze(
        frozen: Boolean,
        packages: Collection<String>,
        freeze: (String, Boolean) -> Boolean,
    ): BatchResult {
        val failed = packages.filterNot { freeze(it, frozen) }
        return BatchResult(
            total = packages.size,
            succeeded = packages.size - failed.size,
            failed = failed,
        )
    }

    fun setListFrozen(
        frozen: Boolean,
        packages: Collection<String>,
    ): BatchResult {
        val targets = packages.filter { it != BuildConfig.APPLICATION_ID }
        val result = batchFreeze(frozen, targets, ::setAppFrozenInternal)
        if (result.succeeded > 0) AppMetaCache.invalidateState(targets)
        return result
    }

    fun setAppFrozen(
        packageName: String,
        frozen: Boolean,
    ): Boolean =
        setAppFrozenInternal(packageName, frozen).also {
            if (it) AppMetaCache.invalidateState(listOf(packageName))
        }

    private fun setAppFrozenInternal(
        packageName: String,
        frozen: Boolean,
    ): Boolean = AppFrozenDispatch.setAppFrozen(packageName, frozen)

// TODO: replace the pm/cmd shell calls below with a libsu RootService (root) and a
    // ShizukuBinderWrapper (Shizuku) that call IPackageManager.deletePackageAsUser /
    // installExistingPackageAsUser and ActivityManager.getRunningAppProcesses directly, so we
    // drop the shell parsing (ps/dumpsys) and get structured results instead of exit codes + text.
    fun uninstallApp(packageName: String): Pair<Boolean, String?> {
        val result: Pair<Boolean, String?> =
            when {
                // SU/Shizuku own the uninstall and surface errors; OWNER/DHIZUKU fall back to
                // the system dialog on failure; other modes always use the system dialog.
                freezeProvider?.supports(ProviderCapability.UNINSTALL) != true -> {
                    HUI.startActivity(Intent.ACTION_DELETE, HPackages.packageUri(packageName))
                    false to null
                }

                freezeProvider == FreezeProvider.ROOT_SHELL || freezeProvider == FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER -> {
                    HShell.uninstallApp(packageName)
                }

                freezeProvider == FreezeProvider.SHIZUKU -> {
                    HShizuku.uninstallApp(packageName)
                }

                freezeProvider == FreezeProvider.DEVICE_OWNER && HPolicy.uninstallApp(packageName) -> {
                    true to null
                }

                freezeProvider == FreezeProvider.DHIZUKU && HDhizuku.uninstallApp(packageName) -> {
                    true to null
                }

                else -> {
                    HUI.startActivity(Intent.ACTION_DELETE, HPackages.packageUri(packageName))
                    false to null
                }
            }
        return result
    }

    fun reinstallApp(packageName: String): Pair<Boolean, String?> =
        when {
            freezeProvider?.supports(ProviderCapability.REINSTALL) != true -> false to null
            freezeProvider == FreezeProvider.ROOT_SHELL || freezeProvider == FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER -> HShell.reinstallApp(packageName)
            freezeProvider == FreezeProvider.SHIZUKU -> HShizuku.reinstallApp(packageName)
            else -> false to null
        }

    val supportsForceStop: Boolean
        get() = freezeProvider?.supports(ProviderCapability.FORCE_STOP) == true

    fun forceStopApp(packageName: String): Boolean {
        val provider = freezeProvider?.takeIf { it.supports(ProviderCapability.FORCE_STOP) }
        return provider?.let {
            when (it) {
                FreezeProvider.ROOT_SHELL, FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER -> HShell.forceStopApp(packageName)
                FreezeProvider.SHIZUKU -> HShizuku.forceStopApp(packageName)
                FreezeProvider.DEVICE_OWNER, FreezeProvider.DHIZUKU, FreezeProvider.PRIVILEGED_APP -> HPackages.forceStopApp(packageName)
                FreezeProvider.ISLAND -> false
            }
        } ?: false
    }

    suspend fun execute(command: String): Pair<Int, String?> =
        withContext(Dispatchers.IO) {
            when {
                freezeProvider?.supports(ProviderCapability.SHELL_COMMANDS) != true -> 0 to null
                freezeProvider == FreezeProvider.ROOT_SHELL || freezeProvider == FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER -> HShell.execute(command, true)
                freezeProvider == FreezeProvider.SHIZUKU -> HShizuku.execute(command)
                else -> 0 to null
            }
        }
}
