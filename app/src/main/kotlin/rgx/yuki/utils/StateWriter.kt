package rgx.yuki.utils

import androidx.room3.withWriteTransaction
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiAppInfo

/**
 * Single-writer boundary for the authoritative checked-apps/tags state.
 *
 * Every mutation serializes through [writeMutex] and runs inside one Room write transaction
 * ([withWriteTransaction]), so UI toggles, imports, and restores cannot interleave. Normal UI
 * actions use row-level DAO mutations; full-table replace is reserved for import/restore only.
 */
internal object StateWriter {
    private val writeMutex = Mutex()

    private val db: AppMetadataDatabase get() = AppMetaCache.database()

    // One-shot import marker, shared with YukiDataStore.importFromJsonOnce.
    internal const val JSON_IMPORTED_KEY = "json_imported"
    internal const val JSON_IMPORTED = 1

    private suspend fun <R> write(block: suspend androidx.room3.TransactionScope<R>.() -> R): R = writeMutex.withLock { db.withWriteTransaction(block) }

    // ── Row-level mutations (normal UI actions) ──
    suspend fun setPinned(
        packageName: String,
        pinned: Boolean,
    ): Boolean = write { db.checkedAppDao().updatePinned(packageName, pinned) > 0 }

    suspend fun addChecked(
        packageName: String,
        tagId: Int,
    ): Boolean =
        write {
            val existing = db.checkedAppDao().loadAll().firstOrNull { it.packageName == packageName }
            val result =
                if (existing != null) {
                    val ids = (existing.tagIds.split(",").mapNotNull { it.toIntOrNull() } + tagId).distinct()
                    db.checkedAppDao().updateTagIds(packageName, ids.joinToString(",")) > 0
                } else {
                    db.checkedAppDao().upsert(
                        CheckedAppEntity(packageName = packageName, pinned = false, tagIds = tagId.toString()),
                    )
                    true
                }
            result
        }

    suspend fun removeChecked(packageName: String): Boolean = write { db.checkedAppDao().deleteApp(packageName) > 0 }

    suspend fun setTags(
        packageName: String,
        tagIds: List<Int>,
    ): Boolean = write { db.checkedAppDao().updateTagIds(packageName, tagIds.joinToString(",")) > 0 }

    suspend fun addTag(tag: TagEntity): Boolean =
        write {
            db.tagDao().upsert(tag)
            true
        }

    suspend fun removeTag(id: Int): Boolean = write { db.tagDao().deleteTag(id) > 0 }

    // ── Bulk replace (import / restore only — full table replace is intended here) ──
    // Both tables and the JSON-import completion marker commit in a single Room transaction so a
    // crash mid-import cannot leave data without its marker (or vice versa).
    internal suspend fun importJson(
        apps: List<CheckedAppEntity>,
        tags: List<TagEntity>,
    ) = write {
        db.checkedAppDao().deleteAll()
        db.checkedAppDao().upsertAll(apps)
        db.tagDao().deleteAll()
        db.tagDao().upsertAll(tags)
        db.stateFlagDao().set(StateFlagEntity(JSON_IMPORTED_KEY, JSON_IMPORTED))
    }

    // ── Flush path: row-level diff of the in-memory snapshot against current Room state ──
    // Only changed or removed rows get SQL; untouched rows are skipped. This replaces the previous
    // full-table replaceAll for the normal save/flush path.
    internal suspend fun writeSnapshot(
        apps: List<YukiAppInfo>,
        tags: List<Pair<String, Int>>,
    ) = write {
        val dbApps = db.checkedAppDao().loadAll().associateBy { it.packageName }
        val dbTags = db.tagDao().loadAll().associateBy { it.id }

        val snapshotApps = apps.associateBy { it.packageName }
        dbApps.keys.filter { it !in snapshotApps }.forEach { db.checkedAppDao().deleteApp(it) }
        snapshotApps.values.forEach { app ->
            val entity =
                CheckedAppEntity(packageName = app.packageName, pinned = app.pinned, tagIds = app.tagIdList.joinToString(","))
            if (dbApps[app.packageName] != entity) {
                db.checkedAppDao().upsert(entity)
            }
        }

        val snapshotTags = tags.associateBy { it.second }
        dbTags.keys.filter { it !in snapshotTags }.forEach { db.tagDao().deleteTag(it) }
        snapshotTags.values.forEach { (name, id) ->
            val entity = TagEntity(id = id, name = name)
            if (dbTags[id] != entity) {
                db.tagDao().upsert(entity)
            }
        }
    }
}
