package rgx.yuki.utils

import android.os.Build
import androidx.annotation.RequiresApi
import com.topjohnwu.superuser.Shell
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Builds the `pm suspend` / `pm unsuspend` command.
 *
 * The command must run as the shell user (uid 2000, `AID_SHELL`) instead of root: with root as
 * the calling uid AOSP records the suspending package as "root", then cannot resolve it on
 * unsuspend, so the app stays suspended (and can look disabled).
 */
internal fun pmSuspendCommand(
    packageName: String,
    suspended: Boolean,
    userId: Int,
): String {
    val operation = if (suspended) "suspend" else "unsuspend"
    return "su shell -c 'pm $operation --user $userId $packageName'"
}

object YukiShell {
    init {
        Shell.enableLegacyStderrRedirection = true
        Shell.setDefaultBuilder(Shell.Builder.create())
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var warmupJob: Job? = null

    private fun getCurrentUserId(): Int = execSU("am get-current-user").second?.trim()?.toIntOrNull() ?: 0

    private val userArg: String
        get() = "--user ${getCurrentUserId()}"

    fun start() =
        synchronized(this) {
            if (warmupJob?.isActive == true) return@synchronized
            Shell.getCachedShell()?.let { shell ->
                if (shell.isAlive) return@synchronized
                shell.close()
            }
            warmupJob =
                scope.launch {
                    executeRoot(":")
                    synchronized(this@YukiShell) {
                        warmupJob = null
                        if (!isActive) Shell.getCachedShell()?.close()
                    }
                }
        }

    fun stop() =
        synchronized(this) {
            warmupJob?.cancel()
            warmupJob = null
            Shell.getCachedShell()?.close()
        }

    fun execute(
        command: String,
        root: Boolean,
    ): Pair<Int, String?> =
        if (root) {
            executeRoot(command)
        } else {
            runCatching {
                ProcessBuilder("/system/bin/sh").redirectErrorStream(true).start().run {
                    outputStream.use { it.write(command.toByteArray()) }
                    waitFor() to inputStream.bufferedReader().use { it.readText() }.also { destroy() }
                }
            }.getOrElse { 1 to it.stackTraceToString() }
        }

    private fun executeRoot(command: String): Pair<Int, String?> =
        synchronized(this) {
            runCatching {
                Shell.getCachedShell()?.let { shell ->
                    if (!shell.isAlive) shell.close()
                }
                Shell.cmd(command).exec().let { result ->
                    if (Shell.getCachedShell()?.isAlive == false) Shell.getCachedShell()?.close()
                    result.code to result.out.joinToString("\n").ifBlank { null }
                }
            }.getOrElse { 1 to it.stackTraceToString() }
        }

    private fun execSU(command: String) = execute(command, true)

    val checkSU get() = execSU("whoami").second?.trim() == "root"

    val lockScreen get() = execSU("input keyevent KEYCODE_POWER").first == 0

    fun forceStopApp(packageName: String): Boolean = execSU("am force-stop $userArg $packageName").first == 0

    fun setAppDisabled(
        packageName: String,
        disabled: Boolean,
    ): Boolean = execSU("pm ${if (disabled) "disable" else "enable"} $userArg $packageName").first == 0

    fun setAppHidden(
        packageName: String,
        hidden: Boolean,
    ): Boolean = execSU("pm ${if (hidden) "hide" else "unhide"} $userArg $packageName").first == 0

    fun setAppSuspended(
        packageName: String,
        suspended: Boolean,
    ): Boolean = execSU(pmSuspendCommand(packageName, suspended, getCurrentUserId())).first == 0

    fun uninstallApp(packageName: String): Pair<Boolean, String?> {
        val result =
            execSU(
                "pm ${if (YukiPackages.canUninstallNormally(packageName)) "uninstall" else "uninstall $userArg"} $packageName",
            )
        return (result.first == 0) to result.second
    }

    fun reinstallApp(packageName: String): Pair<Boolean, String?> {
        val user = getCurrentUserId()
        val cmdResult = execSU("cmd package install-existing --user $user $packageName")
        if (cmdResult.first == 0) return true to cmdResult.second
        val pmResult = execSU("pm install-existing --user $user $packageName")
        return (pmResult.first == 0) to (pmResult.second ?: cmdResult.second)
    }

    @RequiresApi(Build.VERSION_CODES.P)
    fun setAppRestricted(
        packageName: String,
        restricted: Boolean,
    ) = execSU(
        "appops set $userArg $packageName RUN_ANY_IN_BACKGROUND ${if (restricted) "ignore" else "allow"}",
    ).first == 0

    fun grantPermission(
        packageName: String,
        permission: String,
    ) = execSU("pm grant $userArg $packageName $permission").first == 0
}
