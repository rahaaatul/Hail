package rgx.yuki.utils

import android.content.Context
import androidx.room3.Room
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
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
import rgx.yuki.YukiAppInfo
import rgx.yuki.YukiData
import rgx.yuki.YukiDataStore
import rgx.yuki.backup.BackupOptions
import rgx.yuki.backup.RestoreOptions
import rgx.yuki.backup.SettingsBackup
import rgx.yuki.utils.AppMetaCache
import rgx.yuki.utils.AppMetadataDatabase
import rgx.yuki.utils.SettingsDataStore
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.nio.charset.StandardCharsets
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(application = YukiApp::class)
class BackupRoundtripTest {
    private lateinit var context: Context
    private lateinit var db: AppMetadataDatabase

    @Before
    fun setUp() {
        val app = RuntimeEnvironment.getApplication() as YukiApp
        YukiApp.setAppForTest(app)
        context = app
        // Seed empty app/tag files so the lazy collections initialize without touching
        // app resources (unavailable under Robolectric), then reset in-memory state.
        val dir = File(context.filesDir.path, "v1")
        dir.mkdirs()
        File(dir, "apps.json").writeText("[]")
        File(dir, "tags.json").writeText("[]")
        // Room is canonical for checked apps and tags, so each test gets its own in-memory store.
        db =
            Room
                .inMemoryDatabaseBuilder(context, AppMetadataDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        AppMetaCache.useDatabaseForTest(db)
        YukiDataStore.resetForTest()
    }

    @After
    fun tearDown() {
        // saveApps()/saveTags() are fire-and-forget; wait for the pending write before the
        // in-memory database is closed so a late write cannot outlive the test.
        runBlocking { YukiData.flush() }
        AppMetaCache.useDatabaseForTest(null)
        db.close()
    }

    @Test
    fun `backup and restore roundtrip preserves apps and tags`() =
        runTest {
            YukiData.checkedList.add(YukiAppInfo("com.example.one", tagIdList = mutableListOf(1)))
            YukiData.checkedList.add(
                YukiAppInfo(
                    packageName = "com.example.two",
                    pinned = true,
                    tagIdList = mutableListOf(3),
                ),
            )
            YukiData.tags.add("Work" to 1)
            YukiData.tags.add("Personal" to 3)

            val outputFile = File(context.cacheDir, "roundtrip-${System.currentTimeMillis()}.yuki")
            assertTrue(
                backup(
                    context,
                    outputFile,
                    BackupOptions(apps = true, tags = true, actions = true, settings = true, whitelist = true),
                ).isSuccess,
            )
            assertTrue(outputFile.exists())

            YukiData.checkedList.clear()
            YukiData.tags.clear()

            assertTrue(
                restore(
                    context,
                    outputFile,
                    RestoreOptions(apps = true, tags = true, actions = true, settings = true, whitelist = true),
                ).isSuccess,
            )

            assertEquals(2, YukiData.checkedList.size)
            assertTrue(YukiData.checkedList.any { it.packageName == "com.example.one" })
            val restoredTwo = YukiData.checkedList.first { it.packageName == "com.example.two" }
            assertTrue(restoredTwo.pinned)
            assertTrue(restoredTwo.whitelisted)
            assertEquals(2, YukiData.tags.size)
            assertTrue(YukiData.tags.any { it.first == "Work" && it.second == 1 })
            assertTrue(YukiData.tags.any { it.first == "Personal" && it.second == 3 })

            outputFile.delete()
        }

    @Test
    fun `restore writes pinned whitelisted and tag ids to room`() =
        runTest {
            YukiData.checkedList.add(YukiAppInfo("com.example.one", tagIdList = mutableListOf(1, 3)))
            YukiData.checkedList.add(
                YukiAppInfo(
                    packageName = "com.example.two",
                    pinned = true,
                    tagIdList = mutableListOf(3),
                ),
            )
            YukiData.tags.add("Work" to 1)
            YukiData.tags.add("Play" to 3)
            YukiData.flush()

            val outputFile = File(context.cacheDir, "room-${System.currentTimeMillis()}.yuki")
            assertTrue(
                backup(
                    context,
                    outputFile,
                    BackupOptions(apps = true, tags = true, actions = true, settings = true, whitelist = true),
                ).isSuccess,
            )

            // Drop the snapshot so the restore has to come from the archive, not from memory.
            YukiDataStore.resetSnapshotForTest()
            YukiData.checkedList.clear()
            YukiData.tags.clear()

            assertTrue(
                restore(
                    context,
                    outputFile,
                    RestoreOptions(apps = true, tags = true, actions = true, settings = true, whitelist = true),
                ).isSuccess,
            )
            // No YukiData.flush() here: restore() must persist the rows before returning success.

            val apps = db.checkedAppDao().loadAll().associateBy { it.packageName }
            assertEquals(2, apps.size)
            assertEquals("1,3", apps.getValue("com.example.one").tagIds)
            val two = apps.getValue("com.example.two")
            assertTrue(two.pinned)
            assertEquals("3", two.tagIds)
            assertEquals(listOf(1, 3), db.tagDao().loadAll().map { it.id })

            outputFile.delete()
        }

    @Test
    fun `restore persists checked apps and tags across a snapshot reload`() =
        runTest {
            YukiData.checkedList.add(YukiAppInfo("com.example.one", tagIdList = mutableListOf(1)))
            YukiData.tags.add("Work" to 1)
            YukiData.flush()

            val outputFile = File(context.cacheDir, "durable-${System.currentTimeMillis()}.yuki")
            assertTrue(
                backup(
                    context,
                    outputFile,
                    BackupOptions(apps = true, tags = true, actions = true, settings = true, whitelist = true),
                ).isSuccess,
            )

            YukiDataStore.resetSnapshotForTest()
            YukiData.checkedList.clear()
            YukiData.tags.clear()

            assertTrue(
                restore(
                    context,
                    outputFile,
                    RestoreOptions(apps = true, tags = true, actions = true, settings = true, whitelist = true),
                ).isSuccess,
            )

            // No YukiData.flush(): if restore() only scheduled the write, the rows would be gone
            // once the snapshot is dropped and reloaded from Room.
            YukiDataStore.resetSnapshotForTest()

            assertEquals(listOf("com.example.one"), YukiData.checkedList.map { it.packageName })
            assertEquals(listOf("Work" to 1), YukiData.tags)

            outputFile.delete()
        }

    @Test
    fun `restore fails on archive referencing an unknown tag id`() {
        runBlocking {
            YukiData.checkedList.add(YukiAppInfo("com.example.one", tagIdList = mutableListOf(99)))
            YukiData.tags.add("Work" to 1)

            val outputFile = File(context.cacheDir, "badtags-${System.currentTimeMillis()}.yuki")
            assertTrue(
                backup(
                    context,
                    outputFile,
                    BackupOptions(apps = true, tags = true, actions = true, settings = true, whitelist = true),
                ).isSuccess,
            )

            YukiData.checkedList.clear()
            YukiData.tags.clear()

            assertFalse(restore(context, outputFile, RestoreOptions(apps = true, tags = true)).isSuccess)

            outputFile.delete()
        }
    }

    @Test
    fun `settings are backed up`() {
        runBlocking {
            SettingsDataStore.updateSettings {
                setSortBy("install")
                setFilterUserApps(false)
                setHomeFontSize(18f)
                setWorkingMode("shizuku_stop")
                setGrayscaleIcon(true)
            }

            val outputFile = File(context.cacheDir, "backup-test-${System.currentTimeMillis()}.yuki")
            assertTrue(
                backup(
                    context,
                    outputFile,
                    BackupOptions(settings = true),
                ).isSuccess,
            )

            val zipFile = ZipFile(outputFile)
            val entry = zipFile.getEntry("settings.bin")
            require(entry != null) { "settings.bin not found in archive" }
            val input: InputStream = zipFile.getInputStream(entry)
            val bytes = input.readBytes()
            val settings = SettingsBackup.parseFrom(bytes)

            assertTrue(settings.hasSortBy())
            assertEquals("install", settings.sortBy)
            assertTrue(settings.hasFilterUserApps())
            assertFalse(settings.filterUserApps)
            assertTrue(settings.hasHomeFontSize())
            assertEquals(18f, settings.homeFontSize, 0.001f)
            assertTrue(settings.hasWorkingMode())
            assertEquals("shizuku_stop", settings.workingMode)
            assertTrue(settings.hasGrayscaleIcon())
            assertTrue(settings.grayscaleIcon)
            // The migration marker is local state and must never leave the device in a backup.
            assertFalse(settings.hasSettingsMigratedFromSp())

            zipFile.close()
            outputFile.delete()
        }
    }

    @Test
    fun `settings are restored`() {
        runBlocking {
            // Pre-seed DataStore with different values, then back them up
            SettingsDataStore.updateSettings {
                setSortBy("name")
                setFilterUserApps(true)
                setHomeFontSize(20f)
                setWorkingMode("default_mode")
                setGrayscaleIcon(false)
            }

            val outputFile = File(context.cacheDir, "restore-test-${System.currentTimeMillis()}.yuki")
            assertTrue(
                backup(
                    context,
                    outputFile,
                    BackupOptions(apps = true, tags = true, actions = true, settings = true, whitelist = true),
                ).isSuccess,
            )

            // Mutate DataStore to different values after backup
            SettingsDataStore.updateSettings {
                setSortBy("mutated")
                setFilterUserApps(false)
                setHomeFontSize(99f)
                setWorkingMode("mutated_mode")
                setGrayscaleIcon(true)
            }

            assertTrue(
                restore(
                    context,
                    outputFile,
                    RestoreOptions(settings = true),
                ).isSuccess,
            )

            // Should match backed-up values, not mutated ones
            val restored = SettingsDataStore.readSettings()
            assertEquals("name", restored.sortBy)
            assertTrue(restored.filterUserApps)
            assertEquals(20f, restored.homeFontSize, 0.001f)
            assertEquals("default_mode", restored.workingMode)
            assertFalse(restored.grayscaleIcon)

            outputFile.delete()
        }
    }

    @Test
    fun `restore preserves non-backed-up fields`() {
        runBlocking {
            // Pre-seed DataStore with non-default values for both fields
            SettingsDataStore.updateSettings {
                setSortBy("preserved")
                setFilterUserApps(true)
            }

            // Manually craft a backup zip whose settings.bin only has sortBy present
            // (filterUserApps absent → hasFilterUserApps() = false → not applied on restore)
            val outputFile = File(context.cacheDir, "preserve-test-${System.currentTimeMillis()}.yuki")
            val settings = SettingsBackup.newBuilder().setSortBy("install").build()
            val byteArray = settings.toByteArray()

            ZipOutputStream(FileOutputStream(outputFile)).use { zos ->
                zos.putNextEntry(ZipEntry("manifest.json"))
                zos.write("{\"format\":\"yuki-backup\",\"version\":1}".toByteArray(StandardCharsets.UTF_8))
                zos.closeEntry()
                zos.putNextEntry(ZipEntry("apps.json"))
                zos.write("[]".toByteArray(StandardCharsets.UTF_8))
                zos.closeEntry()
                zos.putNextEntry(ZipEntry("tags.json"))
                zos.write("[]".toByteArray(StandardCharsets.UTF_8))
                zos.closeEntry()
                zos.putNextEntry(ZipEntry("actions.json"))
                zos.write("[]".toByteArray(StandardCharsets.UTF_8))
                zos.closeEntry()
                zos.putNextEntry(ZipEntry("settings.bin"))
                zos.write(byteArray)
                zos.closeEntry()
            }

            assertTrue(
                restore(
                    context,
                    outputFile,
                    RestoreOptions(settings = true),
                ).isSuccess,
            )

            // sortBy was present in backup → applied; filterUserApps was absent → preserved
            val restored = SettingsDataStore.readSettings()
            assertEquals("install", restored.sortBy)
            assertTrue(restored.filterUserApps)

            outputFile.delete()
        }
    }
}
