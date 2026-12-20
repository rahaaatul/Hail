package rgx.yuki.utils

import android.app.ActivityManager
import android.app.AppOpsManager
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.content.getSystemService
import org.lsposed.hiddenapibypass.HiddenApiBypass
import rgx.yuki.YukiApp.Companion.app
import java.io.File

object YukiPackages {
    val myUserId get() =
        android.os.Process
            .myUserHandle()
            .hashCode()

    fun packageUri(packageName: String) = "package:$packageName"

    @RequiresApi(Build.VERSION_CODES.N)
    fun packageUid(packageName: String) =
        if (YukiTarget.T) {
            app.packageManager.getPackageUid(
                packageName,
                PackageManager.PackageInfoFlags.of(PackageManager.MATCH_UNINSTALLED_PACKAGES.toLong()),
            )
        } else {
            app.packageManager.getPackageUid(packageName, PackageManager.MATCH_UNINSTALLED_PACKAGES)
        }

    fun getInstalledApplications(flags: Int = if (YukiTarget.N) PackageManager.MATCH_UNINSTALLED_PACKAGES else 8192): List<ApplicationInfo> =
        if (YukiTarget.T) {
            app.packageManager.getInstalledApplications(
                PackageManager.ApplicationInfoFlags.of(flags.toLong()),
            )
        } else {
            app.packageManager.getInstalledApplications(flags)
        }

    fun getUnhiddenPackageInfoOrNull(
        packageName: String,
        flags: Int = if (YukiTarget.N) PackageManager.MATCH_UNINSTALLED_PACKAGES else 8192,
    ) = runCatching {
        if (YukiTarget.T) {
            app.packageManager.getPackageInfo(
                packageName,
                PackageManager.PackageInfoFlags.of(flags.toLong()),
            )
        } else {
            app.packageManager.getPackageInfo(packageName, flags)
        }
    }.getOrNull()

    fun getApplicationInfoOrNull(
        packageName: String,
        flags: Int = if (YukiTarget.N) PackageManager.MATCH_UNINSTALLED_PACKAGES else 8192,
    ) = runCatching {
        if (YukiTarget.T) {
            app.packageManager.getApplicationInfo(
                packageName,
                PackageManager.ApplicationInfoFlags.of(flags.toLong()),
            )
        } else {
            app.packageManager.getApplicationInfo(packageName, flags)
        }
    }.getOrNull()

    fun isAppDisabled(packageName: String): Boolean = getApplicationInfoOrNull(packageName)?.enabled?.not() ?: false

    fun isAppHidden(packageName: String): Boolean =
        getApplicationInfoOrNull(packageName)?.let {
            (ApplicationInfo::class.java.getField("privateFlags").get(it) as Int) and 1 == 1
        } ?: false

    fun isAppStopped(packageName: String): Boolean =
        getApplicationInfoOrNull(packageName)?.run { flags and ApplicationInfo.FLAG_STOPPED == ApplicationInfo.FLAG_STOPPED }
            ?: false

    fun isAppSuspended(packageName: String): Boolean =
        getApplicationInfoOrNull(packageName)?.let {
            when {
//            This method will cause NameNotFoundException with uninstalled packages
//            YukiTarget.Q -> app.packageManager.isPackageSuspended(packageName)
                YukiTarget.N -> it.flags and ApplicationInfo.FLAG_SUSPENDED == ApplicationInfo.FLAG_SUSPENDED

                else -> false
            }
        } ?: false

    fun isInstalled(packageName: String): Boolean {
        val info = getApplicationInfoOrNull(packageName, 0)
        // FLAG_INSTALLED alone is not enough: Android keeps reporting installed=true for the user
        // even when the APK is gone (e.g. `pm uninstall -k` then a manual data wipe), so require
        // the sourceDir file to still exist. A null sourceDir means a code-less package.
        return info != null &&
            info.flags and ApplicationInfo.FLAG_INSTALLED != 0 &&
            (info.sourceDir == null || File(info.sourceDir).exists())
    }

    fun isAppUninstalled(packageName: String): Boolean = isInstalled(packageName).not()

    fun isPrivilegedApp(packageName: String): Boolean =
        getApplicationInfoOrNull(packageName)?.let {
            (ApplicationInfo::class.java.getField("privateFlags").get(it) as Int) and 8 == 8
        } ?: false

    fun canUninstallNormally(packageName: String): Boolean {
        val info = getApplicationInfoOrNull(packageName) ?: return false
        return info.flags and ApplicationInfo.FLAG_SYSTEM == 0
    }

    fun forceStopApp(packageName: String): Boolean =
        runCatching {
            app.getSystemService<ActivityManager>()!!.let {
                if (YukiTarget.P) {
                    HiddenApiBypass.invoke(it::class.java, it, "forceStopPackage", packageName)
                } else {
                    it::class.java.getMethod("forceStopPackage", String::class.java).invoke(it, packageName)
                }
            }
            true
        }.getOrElse {
            YukiLog.e(it)
            false
        }

    fun setAppDisabled(
        packageName: String,
        disabled: Boolean,
    ): Boolean {
        getApplicationInfoOrNull(packageName) ?: return false
        if (disabled) forceStopApp(packageName)
        runCatching {
            val newState =
                when {
                    !disabled -> PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    else -> PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                }
            app.packageManager.setApplicationEnabledSetting(packageName, newState, 0)
        }.onFailure {
            YukiLog.e(it)
        }
        return isAppDisabled(packageName) == disabled
    }

    @RequiresApi(Build.VERSION_CODES.P)
    fun setAppRestricted(
        packageName: String,
        restricted: Boolean,
    ): Boolean =
        runCatching {
            app.getSystemService<AppOpsManager>()!!.let {
                HiddenApiBypass.invoke(
                    it::class.java,
                    it,
                    "setMode",
                    "android:run_any_in_background",
                    packageUid(packageName),
                    packageName,
                    if (restricted) AppOpsManager.MODE_IGNORED else AppOpsManager.MODE_ALLOWED,
                )
            }
            true
        }.getOrElse {
            YukiLog.e(it)
            false
        }
}

fun Pair<Int, String?>.toSuccess(): Pair<Boolean, String?> = (first == 0) to second
