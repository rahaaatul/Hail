package rgx.yuki.utils

import android.content.pm.ApplicationInfo
import rgx.yuki.YukiAppInfo
import java.io.File

/**
 * Pure derivation of an [AppMetaCache.Entry] from PackageManager data.
 *
 * Kept apart from [AppMetaCache] so the cache object only owns storage, lifecycle and
 * invalidation, while flag/state mapping and entity conversions are testable in one place.
 */
internal object AppMetaState {
    internal fun installedFrom(info: ApplicationInfo?): Boolean {
        // Mirrors Packages.isInstalled: a broken record keeps FLAG_INSTALLED but its APK is gone.
        return info != null &&
            info.flags and ApplicationInfo.FLAG_INSTALLED != 0 &&
            (info.sourceDir == null || File(info.sourceDir).exists())
    }

    internal fun stateFrom(info: ApplicationInfo?): YukiAppInfo.State {
        if (info == null) return YukiAppInfo.State.NOT_FOUND
        return when {
            !installedFrom(info) -> YukiAppInfo.State.UNINSTALLED
            isSuspended(info) -> YukiAppInfo.State.SUSPENDED
            isHidden(info) -> YukiAppInfo.State.HIDDEN
            isStopped(info) -> YukiAppInfo.State.STOPPED
            isDisabled(info) -> YukiAppInfo.State.DISABLED
            else -> YukiAppInfo.State.ENABLED
        }
    }

    // Packages.isApp* re-query PackageManager for each flag; derive the same checks from a single
    // already-fetched ApplicationInfo so one lookup serves the whole state.
    private fun isSuspended(info: ApplicationInfo): Boolean = Target.N && info.flags and ApplicationInfo.FLAG_SUSPENDED == ApplicationInfo.FLAG_SUSPENDED

    // privateFlags is @hide and absent on some ApplicationInfo instances (test doubles, future
    // platforms); a missing field means the hidden bit cannot be read, so treat it as not hidden.
    private fun isHidden(info: ApplicationInfo): Boolean =
        runCatching {
            (ApplicationInfo::class.java.getField("privateFlags").get(info) as Int) and 1 == 1
        }.getOrDefault(false)

    private fun isStopped(info: ApplicationInfo): Boolean = info.flags and ApplicationInfo.FLAG_STOPPED == ApplicationInfo.FLAG_STOPPED

    private fun isDisabled(info: ApplicationInfo): Boolean = info.enabled.not()

    internal fun toEntry(entity: AppMetadataEntity): AppMetaCache.Entry =
        AppMetaCache.Entry(
            packageName = entity.packageName,
            name = entity.name,
            isSystemApp = entity.systemApp,
            firstInstallTime = entity.firstInstallTime,
            lastUpdateTime = entity.lastUpdateTime,
            flags = entity.flags,
            enabled = entity.enabled,
            installed = entity.installed,
            state = YukiAppInfo.State.values()[entity.frozen.coerceIn(0, YukiAppInfo.State.values().size - 1)],
            sourceSignature = entity.sourceSignature,
        )

    internal fun toEntity(entry: AppMetaCache.Entry): AppMetadataEntity =
        AppMetadataEntity(
            packageName = entry.packageName,
            name = entry.name,
            systemApp = entry.isSystemApp,
            firstInstallTime = entry.firstInstallTime,
            lastUpdateTime = entry.lastUpdateTime,
            flags = entry.flags,
            enabled = entry.enabled,
            installed = entry.installed,
            frozen = entry.state.ordinal,
            sourceSignature = entry.sourceSignature,
        )
}

internal fun AppMetaCache.Entry.withFreshState(info: ApplicationInfo?): AppMetaCache.Entry =
    copy(
        installed = AppMetaState.installedFrom(info),
        state = AppMetaState.stateFrom(info),
        enabled = info?.enabled ?: false,
    )
