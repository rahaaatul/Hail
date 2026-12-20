package rgx.yuki

import android.content.Intent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rgx.yuki.BuildConfig
import rgx.yuki.utils.AppMetaCache
import rgx.yuki.utils.HDhizuku
import rgx.yuki.utils.HPackages
import rgx.yuki.utils.HPolicy
import rgx.yuki.utils.HShell
import rgx.yuki.utils.HShizuku
import rgx.yuki.utils.HUI

object AppManager {
    val lockScreen: Boolean
        get() =
            when {
                YukiSettings.workingMode.startsWith(YukiData.OWNER) -> HPolicy.lockScreen
                YukiSettings.workingMode.startsWith(YukiData.DHIZUKU) -> HDhizuku.lockScreen
                YukiSettings.workingMode.startsWith(YukiData.SU) || YukiSettings.workingMode.startsWith(YukiData.JAILBREAK) -> HShell.lockScreen
                YukiSettings.workingMode.startsWith(YukiData.SHIZUKU) -> HShizuku.lockScreen
                else -> false
            }

    fun isAppFrozen(packageName: String): Boolean =
        when {
            YukiSettings.workingMode.endsWith(YukiData.STOP) -> {
                HPackages.isAppStopped(packageName)
            }

            YukiSettings.workingMode.endsWith(YukiData.DISABLE) -> {
                HPackages.isAppDisabled(packageName)
            }

            YukiSettings.workingMode.endsWith(YukiData.HIDE) -> {
                HPackages.isAppHidden(packageName)
            }

            YukiSettings.workingMode.endsWith(YukiData.SUSPEND) -> {
                HPackages.isAppSuspended(packageName)
            }

            else -> {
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
        val workingMode = YukiSettings.workingMode
        val result: Pair<Boolean, String?> =
            when {
                // SU/Shizuku own the uninstall and surface errors; OWNER/DHIZUKU fall back to
                // the system dialog on failure; other modes always use the system dialog.
                workingMode.startsWith(YukiData.SU) || workingMode.startsWith(YukiData.JAILBREAK) -> {
                    HShell.uninstallApp(packageName)
                }

                workingMode.startsWith(YukiData.SHIZUKU) -> {
                    HShizuku.uninstallApp(packageName)
                }

                workingMode.startsWith(YukiData.OWNER) && HPolicy.uninstallApp(packageName) -> {
                    true to null
                }

                workingMode.startsWith(YukiData.DHIZUKU) && HDhizuku.uninstallApp(packageName) -> {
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
            YukiSettings.workingMode.startsWith(YukiData.SU) || YukiSettings.workingMode.startsWith(YukiData.JAILBREAK) -> HShell.reinstallApp(packageName)
            YukiSettings.workingMode.startsWith(YukiData.SHIZUKU) -> HShizuku.reinstallApp(packageName)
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
                HShell.forceStopApp(packageName)
            }

            workingMode.startsWith(YukiData.SHIZUKU) -> {
                HShizuku.forceStopApp(packageName)
            }

            workingMode.startsWith(YukiData.OWNER) || workingMode.startsWith(YukiData.DHIZUKU) || workingMode.startsWith(YukiData.PRIVAPP) -> {
                HPackages.forceStopApp(packageName)
            }

            else -> {
                false
            }
        }
    }

    suspend fun execute(command: String): Pair<Int, String?> =
        withContext(Dispatchers.IO) {
            when {
                YukiSettings.workingMode.startsWith(YukiData.SU) || YukiSettings.workingMode.startsWith(YukiData.JAILBREAK) -> HShell.execute(command, true)
                YukiSettings.workingMode.startsWith(YukiData.SHIZUKU) -> HShizuku.execute(command)
                else -> 0 to null
            }
        }
}
