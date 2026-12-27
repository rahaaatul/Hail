package rgx.yuki.utils

import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.annotation.RequiresApi
import moe.shizuku.server.IShizukuService
import org.lsposed.hiddenapibypass.HiddenApiBypass
import rikka.shizuku.Shizuku

/**
 * Shizuku commands and the version-specific `pm suspend` invocations.
 *
 * Kept separate from [ShizukuPolicy] so the binder/IPC surface and the package-mutating commands
 * stay cohesive independently.
 */
internal object ShizukuCommands {
    @RequiresApi(Build.VERSION_CODES.Q)
    internal fun setPackagesSuspendedAsUserSinceQ(
        pm: Any,
        packageName: String,
        suspended: Boolean,
    ): Any =
        HiddenApiBypass.invoke(
            pm::class.java,
            pm,
            "setPackagesSuspendedAsUser",
            arrayOf(packageName),
            suspended,
            null,
            null,
            if (suspended) ShizukuPolicy.suspendDialogInfo else null,
            ShizukuPolicy.callerPackage,
            Packages.myUserId,
        )

    @RequiresApi(Build.VERSION_CODES.P)
    internal fun setPackagesSuspendedAsUserSinceP(
        pm: Any,
        packageName: String,
        suspended: Boolean,
    ): Any =
        HiddenApiBypass.invoke(
            pm::class.java,
            pm,
            "setPackagesSuspendedAsUser",
            arrayOf(packageName),
            suspended,
            null,
            null,
            null,
            ShizukuPolicy.callerPackage,
            Packages.myUserId,
        )

    fun uninstallApp(packageName: String): Pair<Boolean, String?> {
        val result =
            execute(
                "pm ${if (Packages.canUninstallNormally(packageName)) "uninstall" else "uninstall --user current"} $packageName",
            )
        return (result.first == 0) to result.second
    }

    fun reinstallApp(packageName: String): Pair<Boolean, String?> {
        val result = execute("cmd package install-existing --user current $packageName")
        return (result.first == 0) to result.second
    }

    fun execute(
        command: String,
        root: Boolean = ShizukuPolicy.isRoot,
    ): Pair<Int, String?> =
        runCatching {
            IShizukuService.Stub
                .asInterface(Shizuku.getBinder())
                .newProcess(arrayOf(if (root) "su" else "sh"), null, null)
                .run {
                    ParcelFileDescriptor.AutoCloseOutputStream(outputStream).use {
                        it.write(command.toByteArray())
                    }
                    val stdout = inputStream.text
                    val code = waitFor()
                    val stderr = errorStream.text
                    destroy()
                    code to stdout.ifBlank { stderr }
                }
        }.getOrElse { 1 to it.stackTraceToString() }

    private val ParcelFileDescriptor.text
        get() = ParcelFileDescriptor.AutoCloseInputStream(this).bufferedReader().use { it.readText() }
}
