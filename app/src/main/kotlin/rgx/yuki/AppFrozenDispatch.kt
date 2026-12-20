package rgx.yuki

import rgx.yuki.BuildConfig
import rgx.yuki.utils.HDhizuku
import rgx.yuki.utils.HIsland
import rgx.yuki.utils.HPackages
import rgx.yuki.utils.HPolicy
import rgx.yuki.utils.HShell
import rgx.yuki.utils.HShizuku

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
            workingMode.startsWith(YukiData.JAILBREAK) -> HPackages.setAppDisabled(packageName, frozen)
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
            YukiData.MODE_OWNER_HIDE -> HPolicy.setAppHidden(packageName, frozen)
            YukiData.MODE_OWNER_SUSPEND -> HPolicy.setAppSuspended(packageName, frozen)
            else -> false
        }

    private fun setDhizukuFrozen(
        packageName: String,
        frozen: Boolean,
        workingMode: String,
    ): Boolean =
        when (workingMode) {
            YukiData.MODE_DHIZUKU_HIDE -> HDhizuku.setAppHidden(packageName, frozen)
            YukiData.MODE_DHIZUKU_SUSPEND -> HDhizuku.setAppSuspended(packageName, frozen)
            else -> false
        }

    private fun setIslandFrozen(
        packageName: String,
        frozen: Boolean,
        workingMode: String,
    ): Boolean =
        when (workingMode) {
            YukiData.MODE_ISLAND_HIDE -> HIsland.setAppHidden(packageName, frozen)
            YukiData.MODE_ISLAND_SUSPEND -> HIsland.setAppSuspended(packageName, frozen)
            else -> false
        }

    private fun setPrivilegedFrozen(
        packageName: String,
        frozen: Boolean,
        workingMode: String,
    ): Boolean =
        when (workingMode) {
            YukiData.MODE_PRIVAPP_STOP -> !frozen || AppManager.forceStopApp(packageName)
            YukiData.MODE_PRIVAPP_DISABLE -> HPackages.setAppDisabled(packageName, frozen)
            else -> false
        }

    private fun setShellFrozen(
        packageName: String,
        frozen: Boolean,
        workingMode: String,
    ): Boolean =
        when (workingMode) {
            YukiData.MODE_SU_STOP -> !frozen || AppManager.forceStopApp(packageName)
            YukiData.MODE_SU_DISABLE -> HShell.setAppDisabled(packageName, frozen)
            YukiData.MODE_SU_HIDE -> HShell.setAppHidden(packageName, frozen)
            YukiData.MODE_SU_SUSPEND -> HShell.setAppSuspended(packageName, frozen)
            else -> false
        }

    private fun setShizukuFrozen(
        packageName: String,
        frozen: Boolean,
        workingMode: String,
    ): Boolean =
        when (workingMode) {
            YukiData.MODE_SHIZUKU_STOP -> !frozen || AppManager.forceStopApp(packageName)
            YukiData.MODE_SHIZUKU_DISABLE -> HShizuku.setAppDisabled(packageName, frozen)
            YukiData.MODE_SHIZUKU_HIDE -> HShizuku.setAppHidden(packageName, frozen)
            YukiData.MODE_SHIZUKU_SUSPEND -> HShizuku.setAppSuspended(packageName, frozen)
            else -> false
        }
}
