package rgx.yuki.utils

import android.content.pm.ApplicationInfo
import java.io.File

/**
 * Package-manager queries for an app's enabled/hidden/stopped/suspended/installed state.
 *
 * Kept separate from [Packages] so the access surface (user id, UIDs, bulk lookups and the
 * package-mutating commands) stays small and cohesive.
 */
internal object PackageState {
    // privateFlags is @hide; these bits are read directly because no public API exposes them.
    private const val PRIVATE_FLAGS_HIDDEN = 1
    private const val PRIVATE_FLAGS_PRIVILEGED = 8

    fun isAppDisabled(packageName: String): Boolean = Packages.getApplicationInfoOrNull(packageName)?.enabled?.not() ?: false

    fun isAppHidden(packageName: String): Boolean =
        Packages.getApplicationInfoOrNull(packageName)?.let {
            (ApplicationInfo::class.java.getField("privateFlags").get(it) as Int) and PRIVATE_FLAGS_HIDDEN == PRIVATE_FLAGS_HIDDEN
        } ?: false

    fun isAppStopped(packageName: String): Boolean =
        Packages.getApplicationInfoOrNull(packageName)?.run { flags and ApplicationInfo.FLAG_STOPPED == ApplicationInfo.FLAG_STOPPED }
            ?: false

    fun isAppSuspended(packageName: String): Boolean =
        Packages.getApplicationInfoOrNull(packageName)?.let {
            when {
                // This method will cause NameNotFoundException with uninstalled packages
                // Target.Q -> app.packageManager.isPackageSuspended(packageName)
                Target.N -> it.flags and ApplicationInfo.FLAG_SUSPENDED == ApplicationInfo.FLAG_SUSPENDED

                else -> false
            }
        } ?: false

    fun isInstalled(packageName: String): Boolean {
        val info = Packages.getApplicationInfoOrNull(packageName, 0)
        // FLAG_INSTALLED alone is not enough: Android keeps reporting installed=true for the user
        // even when the APK is gone (e.g. `pm uninstall -k` then a manual data wipe), so require
        // the sourceDir file to still exist. A null sourceDir means a code-less package.
        return info != null &&
            info.flags and ApplicationInfo.FLAG_INSTALLED != 0 &&
            (info.sourceDir == null || File(info.sourceDir).exists())
    }

    fun isAppUninstalled(packageName: String): Boolean = isInstalled(packageName).not()

    fun isPrivilegedApp(packageName: String): Boolean =
        Packages.getApplicationInfoOrNull(packageName)?.let {
            (ApplicationInfo::class.java.getField("privateFlags").get(it) as Int) and PRIVATE_FLAGS_PRIVILEGED == PRIVATE_FLAGS_PRIVILEGED
        } ?: false
}
