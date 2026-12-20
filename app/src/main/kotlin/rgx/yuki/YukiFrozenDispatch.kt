package rgx.yuki

import rgx.yuki.BuildConfig
import rgx.yuki.utils.Dhizuku
import rgx.yuki.utils.Island
import rgx.yuki.utils.Packages
import rgx.yuki.utils.Policy
import rgx.yuki.utils.Shell
import rgx.yuki.utils.Shizuku

/**
 * Applies the freeze/unfreeze mode selected in [YukiSettings.workingMode] to a single package.
 *
 * Kept out of [YukiAppManager] so the mode dispatch stays a small, exhaustive mapping per working mode
 * family instead of one wide `when` over every mode.
 */
internal object YukiFrozenDispatch {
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
            workingMode.startsWith(YukiData.JAILBREAK) -> Packages.setAppDisabled(packageName, frozen)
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
            YukiData.MODE_OWNER_HIDE -> Policy.setAppHidden(packageName, frozen)
            YukiData.MODE_OWNER_SUSPEND -> Policy.setAppSuspended(packageName, frozen)
            else -> false
        }

    private fun setDhizukuFrozen(
        packageName: String,
        frozen: Boolean,
        workingMode: String,
    ): Boolean =
        when (workingMode) {
            YukiData.MODE_DHIZUKU_HIDE -> Dhizuku.setAppHidden(packageName, frozen)
            YukiData.MODE_DHIZUKU_SUSPEND -> Dhizuku.setAppSuspended(packageName, frozen)
            else -> false
        }

    private fun setIslandFrozen(
        packageName: String,
        frozen: Boolean,
        workingMode: String,
    ): Boolean =
        when (workingMode) {
            YukiData.MODE_ISLAND_HIDE -> Island.setAppHidden(packageName, frozen)
            YukiData.MODE_ISLAND_SUSPEND -> Island.setAppSuspended(packageName, frozen)
            else -> false
        }

    private fun setPrivilegedFrozen(
        packageName: String,
        frozen: Boolean,
        workingMode: String,
    ): Boolean =
        when (workingMode) {
            YukiData.MODE_PRIVAPP_STOP -> !frozen || YukiAppManager.forceStopApp(packageName)
            YukiData.MODE_PRIVAPP_DISABLE -> Packages.setAppDisabled(packageName, frozen)
            else -> false
        }

    private fun setShellFrozen(
        packageName: String,
        frozen: Boolean,
        workingMode: String,
    ): Boolean =
        when (workingMode) {
            YukiData.MODE_SU_STOP -> !frozen || YukiAppManager.forceStopApp(packageName)
            YukiData.MODE_SU_DISABLE -> Shell.setAppDisabled(packageName, frozen)
            YukiData.MODE_SU_HIDE -> Shell.setAppHidden(packageName, frozen)
            YukiData.MODE_SU_SUSPEND -> Shell.setAppSuspended(packageName, frozen)
            else -> false
        }

    private fun setShizukuFrozen(
        packageName: String,
        frozen: Boolean,
        workingMode: String,
    ): Boolean =
        when (workingMode) {
            YukiData.MODE_SHIZUKU_STOP -> !frozen || YukiAppManager.forceStopApp(packageName)
            YukiData.MODE_SHIZUKU_DISABLE -> Shizuku.setAppDisabled(packageName, frozen)
            YukiData.MODE_SHIZUKU_HIDE -> Shizuku.setAppHidden(packageName, frozen)
            YukiData.MODE_SHIZUKU_SUSPEND -> Shizuku.setAppSuspended(packageName, frozen)
            else -> false
        }
}
