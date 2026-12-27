package rgx.yuki

import android.content.pm.ApplicationInfo
import rgx.yuki.utils.AppMetaCache
import rgx.yuki.utils.PackageState
import rgx.yuki.utils.Packages

class YukiAppInfo(
    val packageName: String,
    var pinned: Boolean = false,
    val tagIdList: MutableList<Int> = mutableListOf(0),
) {
    /**
     * Whitelisted is derived from [pinned]: a pinned app is always whitelisted so it is never
     * auto-frozen. There is no separate whitelisted flag; the merged field is [pinned].
     */
    val whitelisted: Boolean get() = pinned

    enum class State {
        NOT_FOUND,
        ENABLED,
        DISABLED,
        SUSPENDED,
        HIDDEN,
        STOPPED,
        UNINSTALLED,
        UNKNOWN,
        ;

        /** True when the app is present but not runnable — disabled or otherwise held by the system. */
        val isFrozen: Boolean
            get() =
                when (this) {
                    DISABLED, SUSPENDED, HIDDEN, STOPPED -> true
                    NOT_FOUND, ENABLED, UNINSTALLED, UNKNOWN -> false
                }
    }

    val applicationInfo: ApplicationInfo? get() = Packages.getApplicationInfoOrNull(packageName)
    val name get() = AppMetaCache.displayName(packageName)
    val isInstalled get() = PackageState.isInstalled(packageName)
    val state get() = AppMetaCache.get(packageName)?.state ?: State.UNKNOWN

    override fun equals(other: Any?): Boolean = other is YukiAppInfo && other.packageName == packageName

    override fun hashCode(): Int = packageName.hashCode()
}
