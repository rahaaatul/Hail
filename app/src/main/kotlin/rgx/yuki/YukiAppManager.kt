package rgx.yuki

import android.content.Intent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rgx.yuki.BuildConfig
import rgx.yuki.utils.AppMetaStore
import rgx.yuki.utils.BatchResult
import rgx.yuki.utils.DevicePolicy
import rgx.yuki.utils.DhizukuPolicy
import rgx.yuki.utils.PackageState
import rgx.yuki.utils.Packages
import rgx.yuki.utils.ShellOperations
import rgx.yuki.utils.ShellPolicy
import rgx.yuki.utils.ShizukuCommands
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
                PackageState.isAppStopped(packageName)
            }

            YukiSettings.workingMode.endsWith(YukiData.DISABLE) -> {
                PackageState.isAppDisabled(packageName)
            }

            YukiSettings.workingMode.endsWith(YukiData.HIDE) -> {
                PackageState.isAppHidden(packageName)
            }

            YukiSettings.workingMode.endsWith(YukiData.SUSPEND) -> {
                PackageState.isAppSuspended(packageName)
            }

            else -> {
                PackageState.isAppDisabled(packageName) ||
                    PackageState.isAppHidden(packageName) ||
                    PackageState.isAppSuspended(packageName)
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
        if (result.succeeded > 0) AppMetaStore.invalidateState(targets)
        return result
    }

    fun setAppFrozen(
        packageName: String,
        frozen: Boolean,
    ): Boolean =
        setAppFrozenInternal(packageName, frozen).also {
            if (it) AppMetaStore.invalidateState(listOf(packageName))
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
                    ShellOperations.uninstallApp(packageName)
                }

                workingMode.startsWith(YukiData.SHIZUKU) -> {
                    ShizukuCommands.uninstallApp(packageName)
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
            YukiSettings.workingMode.startsWith(YukiData.SU) || YukiSettings.workingMode.startsWith(YukiData.JAILBREAK) -> ShellOperations.reinstallApp(packageName)
            YukiSettings.workingMode.startsWith(YukiData.SHIZUKU) -> ShizukuCommands.reinstallApp(packageName)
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
                ShellOperations.forceStopApp(packageName)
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
                YukiSettings.workingMode.startsWith(YukiData.SHIZUKU) -> ShizukuCommands.execute(command)
                else -> 0 to null
            }
        }
}
