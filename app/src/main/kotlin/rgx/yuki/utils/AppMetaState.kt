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

    internal data class EntryCorruption(
        val packageName: String,
        val fields: List<RowValidator.InvalidField>,
    )

    internal data class ValidationOutcome(
        val entry: AppMetaCache.Entry,
        val corruption: EntryCorruption?,
    )

    /**
     * Maps a persisted metadata row to a cache entry without ever inventing a neighbour value.
     *
     * An out-of-range [AppMetadataEntity.frozen] does not coerce: the entry is still built with
     * [AppMetaCache.Entry.state] set to [YukiAppInfo.State.UNKNOWN] ("cannot be determined",
     * not a silent neighbour) and [corruption] reports it so callers can quarantine, flag, or
     * keep serving UNKNOWN. Valid rows return exactly the same entry and `corruption == null`.
     */
    internal fun toEntry(entity: AppMetadataEntity): ValidationOutcome {
        val result = RowValidator.validateStoredState(entity.frozen)
        val corruption =
            when (result) {
                is RowValidator.Result.InvalidValue -> {
                    EntryCorruption(entity.packageName, listOf(RowValidator.InvalidField(result.field, result.reason)))
                }

                RowValidator.Result.Valid -> {
                    null
                }
            }
        val state =
            RowValidator.stateOrNull(entity.frozen)
                ?: YukiAppInfo.State.UNKNOWN
        return ValidationOutcome(
            entry =
                AppMetaCache.Entry(
                    packageName = entity.packageName,
                    name = entity.name,
                    isSystemApp = entity.systemApp,
                    firstInstallTime = entity.firstInstallTime,
                    lastUpdateTime = entity.lastUpdateTime,
                    flags = entity.flags,
                    enabled = entity.enabled,
                    installed = entity.installed,
                    state = state,
                    sourceSignature = entity.sourceSignature,
                ),
            corruption = corruption,
        )
    }

    /** Non-null for rows that parse to a valid state; null for corrupt rows. */
    internal fun toEntryOrNull(entity: AppMetadataEntity): AppMetaCache.Entry? = toEntry(entity).let { outcome -> if (outcome.corruption != null) null else outcome.entry }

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
