package rgx.yuki

import rgx.yuki.BuildConfig
import rgx.yuki.utils.YukiDhizuku
import rgx.yuki.utils.YukiIsland
import rgx.yuki.utils.YukiPackages
import rgx.yuki.utils.YukiPolicy
import rgx.yuki.utils.YukiShell
import rgx.yuki.utils.YukiShizuku

/**
 * Applies the freeze/unfreeze mode selected in [YukiSettings.workingMode] to a single package.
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
        val workingMode = YukiSettings.workingMode
        return when {
            workingMode.startsWith(YukiData.OWNER) -> setOwnerFrozen(packageName, frozen, workingMode)
            workingMode.startsWith(YukiData.DHIZUKU) -> setDhizukuFrozen(packageName, frozen, workingMode)
            workingMode.startsWith(YukiData.ISLAND) -> setIslandFrozen(packageName, frozen, workingMode)
            workingMode.startsWith(YukiData.PRIVAPP) -> setPrivilegedFrozen(packageName, frozen, workingMode)
            workingMode.startsWith(YukiData.JAILBREAK) -> YukiPackages.setAppDisabled(packageName, frozen)
            workingMode.startsWith(YukiData.SU) -> setShellFrozen(packageName, frozen, workingMode)
            workingMode.startsWith(YukiData.SHIZUKU) -> setShizukuFrozen(packageName, frozen, workingMode)
            else -> false
        }
    }

    private fun setOwnerFrozen(
        packageName: String,
        frozen: Boolean,
        workingMode: String,
    ): Boolean =
        when (workingMode) {
            YukiData.MODE_OWNER_HIDE -> YukiPolicy.setAppHidden(packageName, frozen)
            YukiData.MODE_OWNER_SUSPEND -> YukiPolicy.setAppSuspended(packageName, frozen)
            else -> false
        }

    private fun setDhizukuFrozen(
        packageName: String,
        frozen: Boolean,
        workingMode: String,
    ): Boolean =
        when (workingMode) {
            YukiData.MODE_DHIZUKU_HIDE -> YukiDhizuku.setAppHidden(packageName, frozen)
            YukiData.MODE_DHIZUKU_SUSPEND -> YukiDhizuku.setAppSuspended(packageName, frozen)
            else -> false
        }

    private fun setIslandFrozen(
        packageName: String,
        frozen: Boolean,
        workingMode: String,
    ): Boolean =
        when (workingMode) {
            YukiData.MODE_ISLAND_HIDE -> YukiIsland.setAppHidden(packageName, frozen)
            YukiData.MODE_ISLAND_SUSPEND -> YukiIsland.setAppSuspended(packageName, frozen)
            else -> false
        }

    private fun setPrivilegedFrozen(
        packageName: String,
        frozen: Boolean,
        workingMode: String,
    ): Boolean =
        when (workingMode) {
            YukiData.MODE_PRIVAPP_STOP -> !frozen || AppManager.forceStopApp(packageName)
            YukiData.MODE_PRIVAPP_DISABLE -> YukiPackages.setAppDisabled(packageName, frozen)
            else -> false
        }

    private fun setShellFrozen(
        packageName: String,
        frozen: Boolean,
        workingMode: String,
    ): Boolean =
        when (workingMode) {
            YukiData.MODE_SU_STOP -> !frozen || AppManager.forceStopApp(packageName)
            YukiData.MODE_SU_DISABLE -> YukiShell.setAppDisabled(packageName, frozen)
            YukiData.MODE_SU_HIDE -> YukiShell.setAppHidden(packageName, frozen)
            YukiData.MODE_SU_SUSPEND -> YukiShell.setAppSuspended(packageName, frozen)
            else -> false
        }

    private fun setShizukuFrozen(
        packageName: String,
        frozen: Boolean,
        workingMode: String,
    ): Boolean =
        when (workingMode) {
            YukiData.MODE_SHIZUKU_STOP -> !frozen || AppManager.forceStopApp(packageName)
            YukiData.MODE_SHIZUKU_DISABLE -> YukiShizuku.setAppDisabled(packageName, frozen)
            YukiData.MODE_SHIZUKU_HIDE -> YukiShizuku.setAppHidden(packageName, frozen)
            YukiData.MODE_SHIZUKU_SUSPEND -> YukiShizuku.setAppSuspended(packageName, frozen)
            else -> false
        }
}
