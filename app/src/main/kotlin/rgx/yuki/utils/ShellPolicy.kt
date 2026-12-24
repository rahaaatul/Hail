package rgx.yuki.utils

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

object ShellPolicy {
    init {
        Shell.enableLegacyStderrRedirection = true
        Shell.setDefaultBuilder(Shell.Builder.create())
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var warmupJob: Job? = null

    internal fun getCurrentUserId(): Int = execSU("am get-current-user").second?.trim()?.toIntOrNull() ?: 0

    internal val userArg: String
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
                    synchronized(this@ShellPolicy) {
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

    internal fun execSU(command: String) = execute(command, true)

    val checkSU get() = execSU("whoami").second?.trim() == "root"

    val lockScreen get() = execSU("input keyevent KEYCODE_POWER").first == 0
}
