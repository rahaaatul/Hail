package rgx.yuki.extensions

import android.content.pm.PackageInfo
import androidx.core.content.pm.PackageInfoCompat
import rgx.yuki.YukiApp.Companion.app

/**
 * The name of the file when exported to sd card, in the format `AppName-VersionName-VersionNumber.apk`.
 * */
val PackageInfo.exportFileName
    get() = "${applicationInfo?.loadLabel(app.packageManager) ?: packageName}-$versionName-${
        PackageInfoCompat.getLongVersionCode(this)
    }.apk"
