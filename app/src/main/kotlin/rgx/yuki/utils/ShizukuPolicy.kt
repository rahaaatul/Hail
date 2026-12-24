package rgx.yuki.utils

import android.annotation.SuppressLint
import android.app.AppOpsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.view.InputEvent
import android.view.KeyEvent
import androidx.annotation.RequiresApi
import moe.shizuku.server.IShizukuService
import org.lsposed.hiddenapibypass.HiddenApiBypass
import rgx.yuki.BuildConfig
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuBinderWrapper
import rikka.shizuku.SystemServiceHelper

object ShizukuPolicy {
    val isRoot get() = Shizuku.getUid() == 0
    private val callerPackage get() = if (isRoot) BuildConfig.APPLICATION_ID else "com.android.shell"

    private fun asInterface(
        className: String,
        original: IBinder,
    ): Any =
        Class.forName("$className\$Stub").run {
            if (Target.P) {
                HiddenApiBypass.invoke(this, null, "asInterface", ShizukuBinderWrapper(original))
            } else {
                getMethod("asInterface", IBinder::class.java).invoke(null, ShizukuBinderWrapper(original))
            }
        }

    private fun asInterface(
        className: String,
        serviceName: String,
    ): Any = asInterface(className, SystemServiceHelper.getSystemService(serviceName))

    val lockScreen
        get() =
            runCatching {
                val input = asInterface("android.hardware.input.IInputManager", Context.INPUT_SERVICE)
                val inject =
                    input::class.java.getMethod(
                        "injectInputEvent",
                        InputEvent::class.java,
                        Int::class.java,
                    )
                val now = SystemClock.uptimeMillis()
                inject.invoke(
                    input,
                    KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_POWER, 0),
                    0,
                )
                inject.invoke(
                    input,
                    KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_POWER, 0),
                    0,
                )
                true
            }.getOrElse {
                Log.e(it)
                false
            }

    fun forceStopApp(packageName: String): Boolean =
        runCatching {
            asInterface("android.app.IActivityManager", Context.ACTIVITY_SERVICE).let {
                if (Target.P) {
                    HiddenApiBypass.invoke(
                        it::class.java,
                        it,
                        "forceStopPackage",
                        packageName,
                        Packages.myUserId,
                    )
                } else {
                    it::class.java
                        .getMethod(
                            "forceStopPackage",
                            String::class.java,
                            Int::class.java,
                        ).invoke(
                            it,
                            packageName,
                            Packages.myUserId,
                        )
                }
            }
            true
        }.getOrElse {
            Log.e(it)
            false
        }

    fun setAppDisabled(
        packageName: String,
        disabled: Boolean,
    ): Boolean {
        Packages.getApplicationInfoOrNull(packageName) ?: return false
        if (disabled) forceStopApp(packageName)
        runCatching {
            val pm = asInterface("android.content.pm.IPackageManager", "package")
            val newState =
                when {
                    !disabled -> PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    isRoot -> PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                    else -> PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER
                }
            pm::class.java
                .getMethod(
                    "setApplicationEnabledSetting",
                    String::class.java,
                    Int::class.java,
                    Int::class.java,
                    Int::class.java,
                    String::class.java,
                ).invoke(pm, packageName, newState, 0, Packages.myUserId, BuildConfig.APPLICATION_ID)
        }.onFailure {
            Log.e(it)
        }
        return Packages.isAppDisabled(packageName) == disabled
    }

    fun setAppHidden(
        packageName: String,
        hidden: Boolean,
    ): Boolean {
        Packages.getApplicationInfoOrNull(packageName) ?: return false
        if (hidden) forceStopApp(packageName)
        return runCatching {
            val pm = asInterface("android.content.pm.IPackageManager", "package")
            pm::class.java
                .getMethod(
                    "setApplicationHiddenSettingAsUser",
                    String::class.java,
                    Boolean::class.java,
                    Int::class.java,
                ).invoke(pm, packageName, hidden, Packages.myUserId) as Boolean
        }.getOrElse {
            Log.e(it)
            false
        }
    }

    private fun setPackagesSuspendedU(
        pm: Any,
        packageName: String,
        suspended: Boolean,
    ): Any =
        runCatching {
            HiddenApiBypass.invoke(
                pm::class.java,
                pm,
                "setPackagesSuspendedAsUser",
                arrayOf(packageName),
                suspended,
                null,
                null,
                if (suspended) suspendDialogInfo else null,
                0,
                callerPackage,
                Packages.myUserId,
                Packages.myUserId,
            )
        }.getOrElse {
            if (it is NoSuchMethodException) {
                setPackagesSuspendedAsUserSinceQ(pm, packageName, suspended)
            } else {
                throw it
            }
        }

    private fun setPackagesSuspendedQ(
        pm: Any,
        packageName: String,
        suspended: Boolean,
    ): Any =
        runCatching {
            setPackagesSuspendedAsUserSinceQ(pm, packageName, suspended)
        }.getOrElse {
            if (it is NoSuchMethodException) {
                setPackagesSuspendedAsUserSinceP(pm, packageName, suspended)
            } else {
                throw it
            }
        }

    private fun setPackagesSuspendedP(
        pm: Any,
        packageName: String,
        suspended: Boolean,
    ): Any = setPackagesSuspendedAsUserSinceP(pm, packageName, suspended)

    private fun setPackagesSuspendedN(
        pm: Any,
        packageName: String,
        suspended: Boolean,
    ): Any =
        pm::class.java
            .getMethod(
                "setPackagesSuspendedAsUser",
                Array<String>::class.java,
                Boolean::class.java,
                Int::class.java,
            ).invoke(pm, arrayOf(packageName), suspended, Packages.myUserId)

    fun setAppSuspended(
        packageName: String,
        suspended: Boolean,
    ): Boolean {
        Packages.getApplicationInfoOrNull(packageName) ?: return false
        if (Target.P) setAppRestricted(packageName, suspended)
        if (suspended) forceStopApp(packageName)
        return runCatching { suspendPackage(pm(), packageName, suspended) }
            .getOrElse {
                Log.e(it)
                false
            }
    }

    private fun pm(): Any = asInterface("android.content.pm.IPackageManager", "package")

    private fun suspendPackage(
        pm: Any,
        packageName: String,
        suspended: Boolean,
    ): Boolean {
        val result =
            when {
                Target.U -> setPackagesSuspendedU(pm, packageName, suspended)
                Target.Q -> setPackagesSuspendedQ(pm, packageName, suspended)
                Target.P -> setPackagesSuspendedP(pm, packageName, suspended)
                Target.N -> setPackagesSuspendedN(pm, packageName, suspended)
                else -> return false
            }
        return (result as Array<*>).isEmpty()
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun setPackagesSuspendedAsUserSinceQ(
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
            if (suspended) suspendDialogInfo else null,
            callerPackage,
            Packages.myUserId,
        )

    @RequiresApi(Build.VERSION_CODES.P)
    private fun setPackagesSuspendedAsUserSinceP(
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
            callerPackage,
            Packages.myUserId,
        )

    private val suspendDialogInfo: Any
        @RequiresApi(Build.VERSION_CODES.Q)
        @SuppressLint("PrivateApi")
        get() =
            HiddenApiBypass
                .newInstance(
                    Class.forName("android.content.pm.SuspendDialogInfo\$Builder"),
                ).let {
                    // BUTTON_ACTION_UNSUSPEND
                    HiddenApiBypass.invoke(it::class.java, it, "setNeutralButtonAction", 1)
                    HiddenApiBypass.invoke(it::class.java, it, "build")
                }

    @RequiresApi(Build.VERSION_CODES.P)
    fun setAppRestricted(
        packageName: String,
        restricted: Boolean,
    ): Boolean =
        runCatching {
            val appops = asInterface("com.android.internal.app.IAppOpsService", Context.APP_OPS_SERVICE)
            HiddenApiBypass.invoke(
                appops::class.java,
                appops,
                "setMode",
                HiddenApiBypass.invoke(AppOpsManager::class.java, null, "strOpToOp", "android:run_any_in_background"),
                Packages.packageUid(packageName),
                packageName,
                if (restricted) AppOpsManager.MODE_IGNORED else AppOpsManager.MODE_ALLOWED,
            )
            true
        }.getOrElse {
            Log.e(it)
            false
        }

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
        root: Boolean = isRoot,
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
