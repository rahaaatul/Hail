package rgx.yuki

import android.content.Intent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rgx.yuki.BuildConfig
import rgx.yuki.utils.AppMetaCache
import rgx.yuki.utils.BatchResult
import rgx.yuki.utils.DevicePolicy
import rgx.yuki.utils.DhizukuPolicy
import rgx.yuki.utils.Packages
import rgx.yuki.utils.ShellPolicy
import rgx.yuki.utils.ShizukuPolicy
import rgx.yuki.utils.UI

object YukiAppManager {
    val lockScreen: Boolean
        get() =
            when {
                YukiSettings.workingMode.startsWith(YukiData.OWNER) -> DevicePolicy.lockScreen
                YukiSettings.workingMode.startsWith(YukiData.DHIZUKU) -> DhizukuPolicy.lockScreen
                YukiSettings.workingMode.startsWith(YukiData.SU) || YukiSettings.workingMode.startsWith(YukiData.JAILBREAK) -> ShellPolicy.lockScreen
                YukiSettings.workingMode.startsWith(YukiData.SHIZUKU) -> ShizukuPolicy.lockScreen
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
                    ShellPolicy.uninstallApp(packageName)
                }

                workingMode.startsWith(YukiData.SHIZUKU) -> {
                    ShizukuPolicy.uninstallApp(packageName)
                }

                workingMode.startsWith(YukiData.OWNER) && DevicePolicy.uninstallApp(packageName) -> {
                    true to null
                }

                workingMode.startsWith(YukiData.DHIZUKU) && DhizukuPolicy.uninstallApp(packageName) -> {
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
            YukiSettings.workingMode.startsWith(YukiData.SU) || YukiSettings.workingMode.startsWith(YukiData.JAILBREAK) -> ShellPolicy.reinstallApp(packageName)
            YukiSettings.workingMode.startsWith(YukiData.SHIZUKU) -> ShizukuPolicy.reinstallApp(packageName)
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
                ShellPolicy.forceStopApp(packageName)
            }

            workingMode.startsWith(YukiData.SHIZUKU) -> {
                ShizukuPolicy.forceStopApp(packageName)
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
                YukiSettings.workingMode.startsWith(YukiData.SU) || YukiSettings.workingMode.startsWith(YukiData.JAILBREAK) -> ShellPolicy.execute(command, true)
                YukiSettings.workingMode.startsWith(YukiData.SHIZUKU) -> ShizukuPolicy.execute(command)
                else -> 0 to null
            }
        }
}
