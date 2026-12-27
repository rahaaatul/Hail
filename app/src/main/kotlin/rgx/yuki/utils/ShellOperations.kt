package rgx.yuki.utils

import android.os.Build
import androidx.annotation.RequiresApi

/**
 * Shell package operations: the per-app commands that disable, hide, suspend, stop, install or
 * remove apps.
 *
 * Kept separate from [ShellPolicy] so the shell lifecycle (warmup, execution, SU checks) and the
 * per-package commands stay focused on their own responsibilities.
 */
internal object ShellOperations {
    fun forceStopApp(packageName: String): Boolean = ShellPolicy.execSU("am force-stop ${ShellPolicy.userArg} $packageName").first == 0

    fun setAppDisabled(
        packageName: String,
        disabled: Boolean,
    ): Boolean = ShellPolicy.execSU("pm ${if (disabled) "disable" else "enable"} ${ShellPolicy.userArg} $packageName").first == 0

    fun setAppHidden(
        packageName: String,
        hidden: Boolean,
    ): Boolean = ShellPolicy.execSU("pm ${if (hidden) "hide" else "unhide"} ${ShellPolicy.userArg} $packageName").first == 0

    fun setAppSuspended(
        packageName: String,
        suspended: Boolean,
    ): Boolean = ShellPolicy.execSU(pmSuspendCommand(packageName, suspended, ShellPolicy.getCurrentUserId())).first == 0

    fun uninstallApp(packageName: String): Pair<Boolean, String?> {
        val result =
            ShellPolicy.execSU(
                "pm ${if (Packages.canUninstallNormally(packageName)) "uninstall" else "uninstall ${ShellPolicy.userArg}"} $packageName",
            )
        return (result.first == 0) to result.second
    }

    fun reinstallApp(packageName: String): Pair<Boolean, String?> {
        val user = ShellPolicy.getCurrentUserId()
        val cmdResult = ShellPolicy.execSU("cmd package install-existing --user $user $packageName")
        if (cmdResult.first == 0) return true to cmdResult.second
        val pmResult = ShellPolicy.execSU("pm install-existing --user $user $packageName")
        return (pmResult.first == 0) to (pmResult.second ?: cmdResult.second)
    }

    @RequiresApi(Build.VERSION_CODES.P)
    fun setAppRestricted(
        packageName: String,
        restricted: Boolean,
    ) = ShellPolicy
        .execSU(
            "appops set ${ShellPolicy.userArg} $packageName RUN_ANY_IN_BACKGROUND ${if (restricted) "ignore" else "allow"}",
        ).first == 0

    fun grantPermission(
        packageName: String,
        permission: String,
    ) = ShellPolicy.execSU("pm grant ${ShellPolicy.userArg} $packageName $permission").first == 0
}
