package rgx.yuki

import android.content.Intent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rgx.yuki.BuildConfig
import rgx.yuki.utils.AppMetaCache
import rgx.yuki.utils.BatchResult
import rgx.yuki.utils.Dhizuku
import rgx.yuki.utils.Packages
import rgx.yuki.utils.Policy
import rgx.yuki.utils.Shell
import rgx.yuki.utils.Shizuku
import rgx.yuki.utils.UI

object YukiAppManager {
    val lockScreen: Boolean
        get() =
            when {
                YukiSettings.workingMode.startsWith(YukiData.OWNER) -> Policy.lockScreen
                YukiSettings.workingMode.startsWith(YukiData.DHIZUKU) -> Dhizuku.lockScreen
                YukiSettings.workingMode.startsWith(YukiData.SU) || YukiSettings.workingMode.startsWith(YukiData.JAILBREAK) -> Shell.lockScreen
                YukiSettings.workingMode.startsWith(YukiData.SHIZUKU) -> Shizuku.lockScreen
                else -> false
            }

    fun isAppFrozen(packageName: String): Boolean =
        when {
            YukiSettings.workingMode.endsWith(YukiData.STOP) -> {
                Packages.isAppStopped(packageName)
            }

            YukiSettings.workingMode.endsWith(YukiData.DISABLE) -> {
                Packages.isAppDisabled(packageName)
            }

            YukiSettings.workingMode.endsWith(YukiData.HIDE) -> {
                Packages.isAppHidden(packageName)
            }

            YukiSettings.workingMode.endsWith(YukiData.SUSPEND) -> {
                Packages.isAppSuspended(packageName)
            }

            else -> {
                Packages.isAppDisabled(packageName) ||
                    Packages.isAppHidden(packageName) ||
                    Packages.isAppSuspended(packageName)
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
    ): Boolean = YukiFrozenDispatch.setAppFrozen(packageName, frozen)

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
                    Shell.uninstallApp(packageName)
                }

                workingMode.startsWith(YukiData.SHIZUKU) -> {
                    Shizuku.uninstallApp(packageName)
                }

                workingMode.startsWith(YukiData.OWNER) && Policy.uninstallApp(packageName) -> {
                    true to null
                }

                workingMode.startsWith(YukiData.DHIZUKU) && Dhizuku.uninstallApp(packageName) -> {
                    true to null
                }

                else -> {
                    UI.startActivity(Intent.ACTION_DELETE, Packages.packageUri(packageName))
                    false to null
                }
            }
        return result
    }

    fun reinstallApp(packageName: String): Pair<Boolean, String?> =
        when {
            YukiSettings.workingMode.startsWith(YukiData.SU) || YukiSettings.workingMode.startsWith(YukiData.JAILBREAK) -> Shell.reinstallApp(packageName)
            YukiSettings.workingMode.startsWith(YukiData.SHIZUKU) -> Shizuku.reinstallApp(packageName)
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
                Shell.forceStopApp(packageName)
            }

            workingMode.startsWith(YukiData.SHIZUKU) -> {
                Shizuku.forceStopApp(packageName)
            }

            workingMode.startsWith(YukiData.OWNER) || workingMode.startsWith(YukiData.DHIZUKU) || workingMode.startsWith(YukiData.PRIVAPP) -> {
                Packages.forceStopApp(packageName)
            }

            else -> {
                false
            }
        }
    }

    suspend fun execute(command: String): Pair<Int, String?> =
        withContext(Dispatchers.IO) {
            when {
                YukiSettings.workingMode.startsWith(YukiData.SU) || YukiSettings.workingMode.startsWith(YukiData.JAILBREAK) -> Shell.execute(command, true)
                YukiSettings.workingMode.startsWith(YukiData.SHIZUKU) -> Shizuku.execute(command)
                else -> 0 to null
            }
        }
}
