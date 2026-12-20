package rgx.yuki

import android.content.Context
import androidx.room3.Room
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import rgx.yuki.YukiApp
import rgx.yuki.utils.AppMetaCache
import rgx.yuki.utils.AppMetadataDatabase
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(application = YukiApp::class)
class YukiDataRoomImportTest {
    private lateinit var context: Context
    private lateinit var db: AppMetadataDatabase
    private lateinit var dir: File

    @Before
    fun setUp() {
        val app = RuntimeEnvironment.getApplication() as YukiApp
        YukiApp.setAppForTest(app)
        context = app
        db =
            Room
                .inMemoryDatabaseBuilder(context, AppMetadataDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        AppMetaCache.useDatabaseForTest(db)
        YukiDataStore.resetForTest()
        dir = File(context.filesDir, "v1")
        dir.mkdirs()
    }

    @After
    fun tearDown() {
        AppMetaCache.useDatabaseForTest(null)
        db.close()
    }

    @Test
    fun `imports apps and tags from json into room once`() {
        writeJson(
            apps = """[{"package":"com.example.one","pinned":true,"whitelisted":true,"tags":[1,3]}]""",
            tags = """[{"tag":"Work","id":1},{"tag":"Play","id":3}]""",
        )

        val checked = YukiData.checkedList
        assertEquals(1, checked.size)
        assertEquals("com.example.one", checked[0].packageName)
        assertTrue(checked[0].pinned)
        assertTrue(checked[0].whitelisted)
        assertEquals(listOf(1, 3), checked[0].tagIdList)

        assertEquals(listOf("Work" to 1, "Play" to 3), YukiData.tags)

        val apps = db.checkedAppDao().loadAll()
        assertEquals(1, apps.size)
        assertEquals("1,3", apps[0].tagIds)
        assertEquals(listOf(1, 3), db.tagDao().loadAll().map { it.id })
        assertEquals(1, db.stateFlagDao().get("json_imported"))
    }

    @Test
    fun `a whitelisted-only json app imports as pinned`() {
        writeJson(
            apps = """[{"package":"com.example.one","pinned":false,"whitelisted":true,"tags":[1]}]""",
            tags = """[{"tag":"Work","id":1}]""",
        )

        val checked = YukiData.checkedList
        assertEquals(1, checked.size)
        // Whitelisted is merged into pinned so the app is never auto-frozen after the merge.
        assertTrue(checked[0].pinned)
        assertTrue(checked[0].whitelisted)
        assertTrue(
            db
                .checkedAppDao()
                .loadAll()
                .single()
                .pinned,
        )
    }

    @Test
    fun `does not re-import json once the marker is set`() {
        writeJson(
            apps = """[{"package":"com.example.one","pinned":true,"whitelisted":true,"tags":[1,3]}]""",
            tags = """[{"tag":"Work","id":1},{"tag":"Play","id":3}]""",
        )
        assertEquals(1, YukiData.checkedList.size)

        // Change the JSON, then drop only the in-memory snapshot: the marker must prevent re-import.
        writeJsonFiles(
            apps = """[{"package":"com.example.two","pinned":false,"whitelisted":false,"tags":[9]}]""",
            tags = """[{"tag":"Other","id":9}]""",
        )
        YukiDataStore.resetSnapshotForTest()

        assertEquals("com.example.one", YukiData.checkedList.single().packageName)
        assertEquals(
            "1,3",
            db
                .checkedAppDao()
                .loadAll()
                .single()
                .tagIds,
        )
    }

    @Test
    fun `deduplicates apps and tags during the import`() {
        writeJson(
            apps =
                """[
                {"package":"com.example.one","pinned":false,"whitelisted":false,"tags":[1]},
                {"package":"com.example.one","pinned":true,"whitelisted":false,"tags":[1]}
                ]""",
            tags = """[{"tag":"Work","id":1},{"tag":"Work","id":1}]""",
        )

        assertEquals(1, YukiData.checkedList.size)
        assertEquals(1, YukiData.tags.size)
        assertEquals(1, db.checkedAppDao().loadAll().size)
        assertEquals(1, db.tagDao().loadAll().size)
    }

    @Test
    fun `missing json files fall back to the default tag and no apps`() {
        File(dir, "apps.json").delete()
        File(dir, "tags.json").delete()

        assertTrue(YukiData.checkedList.isEmpty())
        assertEquals(listOf("Default" to 0), YukiData.tags)
    }

    @Test
    fun `a malformed tag entry falls back to the default tag`() {
        writeJson(
            apps = "[]",
            tags = """[{"tag":"Work","id":1},{"tag":"Broken"}]""",
        )

        // The whole tags.json parse is guarded: a bad element must not crash the snapshot.
        assertEquals(listOf("Default" to 0), YukiData.tags)
        assertTrue(YukiData.checkedList.isEmpty())
        assertEquals(listOf("Default"), db.tagDao().loadAll().map { it.name })
    }

    @Test
    fun `a malformed app entry is skipped`() {
        writeJson(
            apps = """[{"package":"com.example.good","pinned":true,"whitelisted":false,"tags":[1]},{"pinned":true}]""",
            tags = """[{"tag":"Work","id":1}]""",
        )

        assertEquals(1, YukiData.checkedList.size)
        assertEquals("com.example.good", YukiData.checkedList.single().packageName)
        assertEquals(listOf("com.example.good"), db.checkedAppDao().loadAll().map { it.packageName })
        assertEquals(listOf("Work" to 1), YukiData.tags)
    }

    private fun writeJson(
        apps: String,
        tags: String,
    ) {
        writeJsonFiles(apps, tags)
        YukiDataStore.resetForTest()
    }

    private fun writeJsonFiles(
        apps: String,
        tags: String,
    ) {
        File(dir, "apps.json").writeText(apps)
        File(dir, "tags.json").writeText(tags)
    }
}
