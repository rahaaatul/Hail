package rgx.yuki.utils

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room3.Room
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import rgx.yuki.YukiApp
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(application = YukiApp::class)
class AppMetadataMigrationTest {
    private lateinit var context: Context
    private lateinit var file: File

    @Before
    fun setUp() {
        val app = RuntimeEnvironment.getApplication() as YukiApp
        YukiApp.setAppForTest(app)
        context = app
        file = File(context.filesDir, "migration-test.db")
        file.delete()
    }

    @After
    fun tearDown() {
        file.delete()
    }

    @Test
    fun `migration 6 to 8 adds the new tables and keeps app metadata`() {
        // `exportSchema = false` leaves no schema files for MigrationTestHelper.createDatabase, and
        // KSP is not applied to test sources, so the v6 database is created by hand. The version is
        // stamped into user_version so Room treats the file as a v6 database and runs the migration
        // chain all the way to the current v9 schema.
        SQLiteDatabase
            .openOrCreateDatabase(file.path, null)
            .apply {
                execSQL(
                    "CREATE TABLE app_metadata (" +
                        "packageName TEXT NOT NULL, " +
                        "name TEXT NOT NULL, " +
                        "systemApp INTEGER NOT NULL, " +
                        "firstInstallTime INTEGER NOT NULL, " +
                        "lastUpdateTime INTEGER NOT NULL, " +
                        "flags INTEGER NOT NULL, " +
                        "enabled INTEGER NOT NULL, " +
                        "installed INTEGER NOT NULL, " +
                        "frozen INTEGER NOT NULL DEFAULT 0, " +
                        "sourceSignature TEXT NOT NULL, " +
                        "PRIMARY KEY(packageName))",
                )
                execSQL(
                    "INSERT INTO app_metadata (packageName, name, systemApp, firstInstallTime, " +
                        "lastUpdateTime, flags, enabled, installed, frozen, sourceSignature) " +
                        "VALUES ('com.example.old', 'Old', 0, 0, 0, 0, 1, 1, 0, '')",
                )
                // The v6 schema already has the action tables (added in 2 -> 3); v7 validates every
                // entity, so the fixture must be complete.
                execSQL(
                    "CREATE TABLE IF NOT EXISTS actions (" +
                        "id TEXT NOT NULL, launchPackage TEXT NOT NULL, PRIMARY KEY(id))",
                )
                execSQL(
                    "CREATE TABLE IF NOT EXISTS action_dependencies (" +
                        "actionId TEXT NOT NULL, packageName TEXT NOT NULL, ordering INTEGER NOT NULL, " +
                        "PRIMARY KEY(actionId, packageName), " +
                        "FOREIGN KEY(actionId) REFERENCES actions(id) ON UPDATE NO ACTION ON DELETE CASCADE)",
                )
                version = 6
                close()
            }

        val db =
            Room
                .databaseBuilder(context, AppMetadataDatabase::class.java, file.absolutePath)
                .addMigrations(AppMetaCache.MIGRATION_6_7, AppMetaCache.MIGRATION_7_8, AppMetaCache.MIGRATION_8_9)
                // Robolectric runs the test body on the main thread, so Room's main-thread guard
                // would reject every blocking DAO call below.
                .allowMainThreadQueries()
                .build()

        val migrated = db.appMetadataDao().loadAll()
        assertEquals(1, migrated.size)
        assertEquals("com.example.old", migrated[0].packageName)
        assertEquals("Old", migrated[0].name)

        db.checkedAppDao().upsertAll(listOf(CheckedAppEntity("com.example.new", pinned = true)))
        val checked = db.checkedAppDao().loadAll()
        assertEquals(1, checked.size)
        assertTrue(checked[0].pinned)

        db.tagDao().upsertAll(listOf(TagEntity(id = 2, name = "Work")))
        assertEquals(listOf("Work"), db.tagDao().loadAll().map { it.name })

        // The JSON import marker does not exist until the first import runs.
        assertNull(db.stateFlagDao().get("json_imported"))
        db.close()
    }

    @Test
    fun `migration 7 to 8 merges whitelisted into pinned and drops the column`() {
        // The v7 checked_apps table carries a separate whitelisted column; the v8 schema drops it
        // and folds whitelisted into pinned. The fixture is a complete v7 database so Room only
        // runs 7 -> 8 and then validates the v8 entities.
        createV7Database()

        val db =
            Room
                .databaseBuilder(context, AppMetadataDatabase::class.java, file.absolutePath)
                .addMigrations(AppMetaCache.MIGRATION_7_8, AppMetaCache.MIGRATION_8_9)
                .allowMainThreadQueries()
                .build()

        val checked = db.checkedAppDao().loadAll().associateBy { it.packageName }
        assertEquals(3, checked.size)
        assertTrue(checked.getValue("com.example.whitelisted").pinned)
        assertTrue(checked.getValue("com.example.pinned").pinned)
        assertEquals("1", checked.getValue("com.example.whitelisted").tagIds)
        assertFalse(checked.getValue("com.example.neither").pinned)

        db.close()
    }

    private fun createV7Database() {
        SQLiteDatabase
            .openOrCreateDatabase(file.path, null)
            .apply {
                execSQL(
                    "CREATE TABLE app_metadata (" +
                        "packageName TEXT NOT NULL, " +
                        "name TEXT NOT NULL, " +
                        "systemApp INTEGER NOT NULL, " +
                        "firstInstallTime INTEGER NOT NULL, " +
                        "lastUpdateTime INTEGER NOT NULL, " +
                        "flags INTEGER NOT NULL, " +
                        "enabled INTEGER NOT NULL, " +
                        "installed INTEGER NOT NULL, " +
                        "frozen INTEGER NOT NULL DEFAULT 0, " +
                        "sourceSignature TEXT NOT NULL, " +
                        "PRIMARY KEY(packageName))",
                )
                execSQL(
                    "CREATE TABLE IF NOT EXISTS actions (" +
                        "id TEXT NOT NULL, launchPackage TEXT NOT NULL, PRIMARY KEY(id))",
                )
                execSQL(
                    "CREATE TABLE IF NOT EXISTS action_dependencies (" +
                        "actionId TEXT NOT NULL, packageName TEXT NOT NULL, ordering INTEGER NOT NULL, " +
                        "PRIMARY KEY(actionId, packageName), " +
                        "FOREIGN KEY(actionId) REFERENCES actions(id) ON UPDATE NO ACTION ON DELETE CASCADE)",
                )
                execSQL(
                    "CREATE TABLE IF NOT EXISTS checked_apps (" +
                        "packageName TEXT NOT NULL, " +
                        "pinned INTEGER NOT NULL, " +
                        "whitelisted INTEGER NOT NULL, " +
                        "tagIds TEXT NOT NULL, " +
                        "PRIMARY KEY(packageName))",
                )
                // A whitelisted-only app must become pinned; pinned and neither keep their state.
                execSQL(
                    "INSERT INTO checked_apps (packageName, pinned, whitelisted, tagIds) VALUES " +
                        "('com.example.whitelisted', 0, 1, '1'), " +
                        "('com.example.pinned', 1, 0, '1'), " +
                        "('com.example.neither', 0, 0, '')",
                )
                execSQL(
                    "CREATE TABLE IF NOT EXISTS tags (" +
                        "id INTEGER NOT NULL, name TEXT NOT NULL, PRIMARY KEY(id))",
                )
                execSQL(
                    "CREATE TABLE IF NOT EXISTS state_flags (" +
                        "key TEXT NOT NULL, value INTEGER NOT NULL, PRIMARY KEY(key))",
                )
                version = 7
                close()
            }
    }
}
