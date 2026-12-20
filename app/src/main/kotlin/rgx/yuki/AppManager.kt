package rgx.yuki

import android.content.Intent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rgx.yuki.BuildConfig
import rgx.yuki.utils.AppMetaCache
import rgx.yuki.utils.YukiDhizuku
import rgx.yuki.utils.YukiPackages
import rgx.yuki.utils.YukiPolicy
import rgx.yuki.utils.YukiShell
import rgx.yuki.utils.YukiShizuku
import rgx.yuki.utils.YukiUI

object AppManager {
    val lockScreen: Boolean
        get() =
            when {
                YukiSettings.workingMode.startsWith(YukiData.OWNER) -> YukiPolicy.lockScreen
                YukiSettings.workingMode.startsWith(YukiData.DHIZUKU) -> YukiDhizuku.lockScreen
                YukiSettings.workingMode.startsWith(YukiData.SU) || YukiSettings.workingMode.startsWith(YukiData.JAILBREAK) -> YukiShell.lockScreen
                YukiSettings.workingMode.startsWith(YukiData.SHIZUKU) -> YukiShizuku.lockScreen
                else -> false
            }

    fun isAppFrozen(packageName: String): Boolean =
        when {
            YukiSettings.workingMode.endsWith(YukiData.STOP) -> {
                YukiPackages.isAppStopped(packageName)
            }

            YukiSettings.workingMode.endsWith(YukiData.DISABLE) -> {
                YukiPackages.isAppDisabled(packageName)
            }

            YukiSettings.workingMode.endsWith(YukiData.HIDE) -> {
                YukiPackages.isAppHidden(packageName)
            }

            YukiSettings.workingMode.endsWith(YukiData.SUSPEND) -> {
                YukiPackages.isAppSuspended(packageName)
            }

            else -> {
                YukiPackages.isAppDisabled(packageName) ||
                    YukiPackages.isAppHidden(packageName) ||
                    YukiPackages.isAppSuspended(packageName)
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
        val workingMode = YukiSettings.workingMode
        val result: Pair<Boolean, String?> =
            when {
                // SU/Shizuku own the uninstall and surface errors; OWNER/DHIZUKU fall back to
                // the system dialog on failure; other modes always use the system dialog.
                workingMode.startsWith(YukiData.SU) || workingMode.startsWith(YukiData.JAILBREAK) -> {
                    YukiShell.uninstallApp(packageName)
                }

                workingMode.startsWith(YukiData.SHIZUKU) -> {
                    YukiShizuku.uninstallApp(packageName)
                }

                workingMode.startsWith(YukiData.OWNER) && YukiPolicy.uninstallApp(packageName) -> {
                    true to null
                }

                workingMode.startsWith(YukiData.DHIZUKU) && YukiDhizuku.uninstallApp(packageName) -> {
                    true to null
                }

                else -> {
                    YukiUI.startActivity(Intent.ACTION_DELETE, YukiPackages.packageUri(packageName))
                    false to null
                }
            }
        return result
    }

    fun reinstallApp(packageName: String): Pair<Boolean, String?> =
        when {
            YukiSettings.workingMode.startsWith(YukiData.SU) || YukiSettings.workingMode.startsWith(YukiData.JAILBREAK) -> YukiShell.reinstallApp(packageName)
            YukiSettings.workingMode.startsWith(YukiData.SHIZUKU) -> YukiShizuku.reinstallApp(packageName)
            else -> false to null
        }

    val supportsForceStop: Boolean
        get() =
            YukiSettings.workingMode.let {
                it.startsWith(YukiData.SU) ||
                    it.startsWith(YukiData.JAILBREAK) ||
                    it.startsWith(YukiData.SHIZUKU) ||
                    it.startsWith(YukiData.OWNER) ||
                    it.startsWith(YukiData.DHIZUKU) ||
                    it.startsWith(YukiData.PRIVAPP)
            }

    fun forceStopApp(packageName: String): Boolean {
        val workingMode = YukiSettings.workingMode
        return when {
            workingMode.startsWith(YukiData.SU) || workingMode.startsWith(YukiData.JAILBREAK) -> {
                YukiShell.forceStopApp(packageName)
            }

            workingMode.startsWith(YukiData.SHIZUKU) -> {
                YukiShizuku.forceStopApp(packageName)
            }

            workingMode.startsWith(YukiData.OWNER) || workingMode.startsWith(YukiData.DHIZUKU) || workingMode.startsWith(YukiData.PRIVAPP) -> {
                YukiPackages.forceStopApp(packageName)
            }

            else -> {
                false
            }
        }
    }

    suspend fun execute(command: String): Pair<Int, String?> =
        withContext(Dispatchers.IO) {
            when {
                YukiSettings.workingMode.startsWith(YukiData.SU) || YukiSettings.workingMode.startsWith(YukiData.JAILBREAK) -> YukiShell.execute(command, true)
                YukiSettings.workingMode.startsWith(YukiData.SHIZUKU) -> YukiShizuku.execute(command)
                else -> 0 to null
            }
        }
}
