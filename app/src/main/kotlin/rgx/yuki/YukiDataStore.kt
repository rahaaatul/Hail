package rgx.yuki

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.utils.AppMetaCache
import rgx.yuki.utils.CheckedAppEntity
import rgx.yuki.utils.Files
import rgx.yuki.utils.Log
import rgx.yuki.utils.RowValidator
import rgx.yuki.utils.StateFlagEntity
import rgx.yuki.utils.StateWriter
import rgx.yuki.utils.TagEntity
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Room-backed store for the checked apps and tags that used to live in `apps.json` / `tags.json`.
 *
 * Room is canonical. The JSON files are read exactly once, guarded by a `state_flags` marker, and
 * then left on disk untouched as a read-only fallback. The public API keeps returning the same
 * mutable list instances so existing callers can mutate and re-read them without change.
 *
 * All persistence writes funnel through [StateWriter], the single-writer boundary: normal UI
 * actions become row-level mutations (no full-table replaceAll), and the JSON import commits data
 * plus its completion marker in one Room transaction.
 */
internal object YukiDataStore {
    private const val JSON_NOT_IMPORTED = 0
    private const val DEFAULT_TAG_NAME = "Default"
    private const val DEFAULT_TAG_ID = 0

    private val dir get() = "${app.filesDir.path}/v1"
    private val appsPath get() = "$dir/apps.json"
    private val tagsPath get() = "$dir/tags.json"

    internal val scope =
        CoroutineScope(
            SupervisorJob() +
                Dispatchers.IO +
                // A failed background save is logged (never swallowed silently) and does not escape
                // as an uncaught exception that would fail unrelated runTest tests.
                CoroutineExceptionHandler { _, throwable -> Log.e(throwable) },
        )

    /** The most recent fire-and-forget save; [flush] joins it so the write is durable on return. */
    @Volatile
    private var pendingSave: Job? = null

    /**
     * The mutable lists handed out to callers. They are copy-on-write so the UI can mutate them
     * while [writeSnapshot] walks them on a background write without a concurrent modification.
     */
    private class Snapshot(
        val apps: MutableList<YukiAppInfo> = CopyOnWriteArrayList(),
        val tags: MutableList<Pair<String, Int>> = CopyOnWriteArrayList(),
    )

    @Volatile
    private var snapshot: Snapshot? = null

    val checkedList: MutableList<YukiAppInfo> get() = snapshot().apps

    val tags: MutableList<Pair<String, Int>> get() = snapshot().tags

    /** Loads the snapshot off the main thread; safe to call before the first access. */
    fun warmUp() {
        scope.launch { snapshot() }
    }

    fun save() {
        pendingSave = scope.launch { writeSnapshot() }
    }

    /** Writes both snapshots synchronously; callers that must know the rows are durable use this. */
    suspend fun flush() {
        withContext(Dispatchers.IO) {
            // Joining the newest pending save also waits for any earlier save still ahead of it.
            pendingSave?.join()
            writeSnapshot()
        }
    }

    internal fun resetForTest() {
        YukiData.resetCheckedPackagesStateForTest()
        resetSnapshotForTest()
        val db = AppMetaCache.database()
        db.checkedAppDao().deleteAll()
        db.tagDao().deleteAll()
        db.stateFlagDao().set(StateFlagEntity(StateWriter.JSON_IMPORTED_KEY, JSON_NOT_IMPORTED))
    }

    /** Drops only the in-memory snapshot, keeping the Room rows and the import marker. */
    internal fun resetSnapshotForTest() {
        YukiData.resetCheckedPackagesStateForTest()
        synchronized(this) { snapshot = null }
    }

    private fun snapshot(): Snapshot =
        snapshot ?: synchronized(this) {
            snapshot ?: runBlocking {
                withContext(Dispatchers.IO) {
                    importFromJsonOnce()
                    val db = AppMetaCache.database()
                    Snapshot(
                        apps = CopyOnWriteArrayList(db.checkedAppDao().loadAll().map { it.toYukiAppInfo() }),
                        tags = CopyOnWriteArrayList(db.tagDao().loadAll().map { it.name to it.id }),
                    )
                }
            }.also { snapshot = it }
        }

    /** Row-level diff write of the current snapshot to Room, inside one StateWriter transaction. */
    private suspend fun writeSnapshot() {
        val current = snapshot()
        // Copy first: the UI mutates the live copy-on-write lists while this write is running.
        StateWriter.writeSnapshot(current.apps.toList(), current.tags.toList())
    }

    private suspend fun importFromJsonOnce() {
        val db = AppMetaCache.database()
        if (db.stateFlagDao().get(StateWriter.JSON_IMPORTED_KEY) == StateWriter.JSON_IMPORTED) return
        // Data and the completion marker commit atomically; a crash cannot leave data without its
        // marker (or resurrect stale data on the next launch).
        StateWriter.importJson(readAppsFromJson(), readTagsFromJson())
    }

    private fun readTagsFromJson(): List<TagEntity> {
        val raw = Files.read(tagsPath)?.takeIf { it.isNotBlank() }
        val json = raw?.let { runCatching { JSONArray(it) }.getOrNull() }
        val tags =
            json?.let { source ->
                runCatching {
                    val parsed = mutableListOf<TagEntity>()
                    for (i in 0 until source.length()) {
                        with(source.getJSONObject(i)) {
                            parsed.add(TagEntity(id = getInt(YukiData.KEY_ID), name = getString(YukiData.KEY_TAG)))
                        }
                    }
                    parsed
                }.getOrNull()
            }
        // A single malformed element must not take the whole tag list down; fall back to the
        // default tag exactly like a missing or unreadable file does.
        return tags?.distinctBy { it.id }
            ?: listOf(TagEntity(id = DEFAULT_TAG_ID, name = DEFAULT_TAG_NAME))
    }

    private fun readAppsFromJson(): List<CheckedAppEntity> {
        val raw = Files.read(appsPath)?.takeIf { it.isNotBlank() }
        val json = raw?.let { runCatching { JSONArray(it) }.getOrNull() }
        val apps =
            json?.let { source ->
                val parsed = mutableListOf<CheckedAppEntity>()
                for (i in 0 until source.length()) {
                    // Skip a malformed entry and keep the valid ones; one bad row must not lose the list.
                    val entity = runCatching { source.getJSONObject(i).toCheckedAppEntity() }.getOrNull()
                    if (entity != null) parsed.add(entity)
                }
                parsed
            }
        return apps?.distinctBy { it.packageName } ?: emptyList()
    }
}

private fun JSONObject.toCheckedAppEntity() =
    CheckedAppEntity(
        packageName = getString(YukiData.KEY_PACKAGE),
        // Whitelisted is merged into pinned: an app whitelisted in an old JSON file must stay
        // pinned so it is never auto-frozen after the merge.
        pinned = optBoolean(YukiData.KEY_PINNED) || optBoolean(YukiData.KEY_WHITELISTED),
        tagIds =
            optJSONArray(YukiData.KEY_TAGS)?.let { list ->
                MutableList(list.length()) { index -> list.getInt(index).toString() }.joinToString(",")
            } ?: optInt(YukiData.KEY_TAG).toString(),
    )

private fun CheckedAppEntity.toYukiAppInfo(): YukiAppInfo {
    val result = RowValidator.validateCheckedApp(this)
    // A quarantined row is not reinterpreted: no token is dropped and no neighbour is used.
    // The raw tagIds stay on the entity; the in-memory list is empty so the bad ids cannot
    // silently narrow the app's membership. The raw string is preserved in the entity.
    if (!result.isValid) {
        android.util.Log.e("Quarantine", "checked_apps row $packageName has invalid tagIds: $tagIds")
        return YukiAppInfo(packageName = packageName, pinned = pinned, tagIdList = mutableListOf())
    }
    return YukiAppInfo(
        packageName = packageName,
        pinned = pinned,
        tagIdList = result.tagIds.toMutableList(),
    )
}
