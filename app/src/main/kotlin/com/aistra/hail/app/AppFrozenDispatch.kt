package com.aistra.hail.app

import com.aistra.hail.BuildConfig
import com.aistra.hail.utils.HDhizuku
import com.aistra.hail.utils.HIsland
import com.aistra.hail.utils.HPackages
import com.aistra.hail.utils.HPolicy
import com.aistra.hail.utils.HShell
import com.aistra.hail.utils.HShizuku

/**
 * Applies the provider and freeze mode selected in [HailSettings.freezeConfiguration] to a package.
 *
 * Kept out of [AppManager] so the mode dispatch stays a small, exhaustive mapping per working mode
 * family instead of one wide `when` over every mode.
 */
internal object AppFrozenDispatch {
    fun setAppFrozen(
        packageName: String,
        frozen: Boolean,
    ): Boolean {
        if (packageName == BuildConfig.APPLICATION_ID) return false
        return HailSettings.freezeConfiguration?.let { configuration ->
            dispatch(packageName, frozen, configuration)
        } ?: false
    }

    private fun dispatch(
        packageName: String,
        frozen: Boolean,
        configuration: FreezeConfiguration,
    ): Boolean =
        when (configuration.provider) {
            FreezeProvider.DEVICE_OWNER -> setOwnerFrozen(packageName, frozen, configuration.mode)
            FreezeProvider.DHIZUKU -> setDhizukuFrozen(packageName, frozen, configuration.mode)
            FreezeProvider.ISLAND -> setIslandFrozen(packageName, frozen, configuration.mode)
            FreezeProvider.PRIVILEGED_APP -> setPrivilegedFrozen(packageName, frozen, configuration.mode)
            FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER -> HPackages.setAppDisabled(packageName, frozen)
            FreezeProvider.ROOT_SHELL -> setShellFrozen(packageName, frozen, configuration.mode)
            FreezeProvider.SHIZUKU -> setShizukuFrozen(packageName, frozen, configuration.mode)
        }

    private fun setOwnerFrozen(
        packageName: String,
        frozen: Boolean,
        mode: FreezeMode,
    ): Boolean =
        when (mode) {
            FreezeMode.HIDE -> HPolicy.setAppHidden(packageName, frozen)
            FreezeMode.SUSPEND -> HPolicy.setAppSuspended(packageName, frozen)
            else -> false
        }

    private fun setDhizukuFrozen(
        packageName: String,
        frozen: Boolean,
        mode: FreezeMode,
    ): Boolean =
        when (mode) {
            FreezeMode.HIDE -> HDhizuku.setAppHidden(packageName, frozen)
            FreezeMode.SUSPEND -> HDhizuku.setAppSuspended(packageName, frozen)
            else -> false
        }

    private fun setIslandFrozen(
        packageName: String,
        frozen: Boolean,
        mode: FreezeMode,
    ): Boolean =
        when (mode) {
            FreezeMode.HIDE -> HIsland.setAppHidden(packageName, frozen)
            FreezeMode.SUSPEND -> HIsland.setAppSuspended(packageName, frozen)
            else -> false
        }

    private fun setPrivilegedFrozen(
        packageName: String,
        frozen: Boolean,
        mode: FreezeMode,
    ): Boolean =
        when (mode) {
            FreezeMode.FORCE_STOP -> !frozen || AppManager.forceStopApp(packageName)
            FreezeMode.DISABLE -> HPackages.setAppDisabled(packageName, frozen)
            else -> false
        }

    private fun setShellFrozen(
        packageName: String,
        frozen: Boolean,
        mode: FreezeMode,
    ): Boolean =
        when (mode) {
            FreezeMode.FORCE_STOP -> !frozen || AppManager.forceStopApp(packageName)
            FreezeMode.DISABLE -> HShell.setAppDisabled(packageName, frozen)
            FreezeMode.HIDE -> HShell.setAppHidden(packageName, frozen)
            FreezeMode.SUSPEND -> HShell.setAppSuspended(packageName, frozen)
        }

    private fun setShizukuFrozen(
        packageName: String,
        frozen: Boolean,
        mode: FreezeMode,
    ): Boolean =
        when (mode) {
            FreezeMode.FORCE_STOP -> !frozen || AppManager.forceStopApp(packageName)
            FreezeMode.DISABLE -> HShizuku.setAppDisabled(packageName, frozen)
            FreezeMode.HIDE -> HShizuku.setAppHidden(packageName, frozen)
            FreezeMode.SUSPEND -> HShizuku.setAppSuspended(packageName, frozen)
        }
}
