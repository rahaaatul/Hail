package rgx.yuki

import androidx.room3.Room
import kotlinx.coroutines.runBlocking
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
import rgx.yuki.utils.SettingsData
import rgx.yuki.utils.SettingsDataStore
import java.util.concurrent.CopyOnWriteArrayList

@RunWith(RobolectricTestRunner::class)
@Config(application = YukiApp::class)
class YukiDataTest {
    private lateinit var db: AppMetadataDatabase

    @Before
    fun setUp() {
        val app = RuntimeEnvironment.getApplication() as YukiApp
        YukiApp.setAppForTest(app)
        db =
            Room
                .inMemoryDatabaseBuilder(app, AppMetadataDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        AppMetaCache.useDatabaseForTest(db)
        YukiDataStore.resetForTest()
        SettingsDataStore.resetForTest()
        YukiSettings.resetSettingsForTest()
    }

    @After
    fun tearDown() {
        AppMetaCache.useDatabaseForTest(null)
        db.close()
    }

    @Test
    fun `working mode default is correct`() {
        assertEquals("default", YukiData.MODE_DEFAULT)
    }

    @Test
    fun `working mode shizuku hide is correct`() {
        assertEquals("shizuku_hide", YukiData.MODE_SHIZUKU_HIDE)
    }

    @Test
    fun `working mode island hide is correct`() {
        assertEquals("island_hide", YukiData.MODE_ISLAND_HIDE)
    }

    @Test
    fun `MODE constants combine prefix and suffix correctly`() {
        assertEquals("shizuku_stop", YukiData.MODE_SHIZUKU_STOP)
        assertEquals("su_disable", YukiData.MODE_SU_DISABLE)
        assertEquals("owner_suspend", YukiData.MODE_OWNER_SUSPEND)
        assertEquals("privapp_stop", YukiData.MODE_PRIVAPP_STOP)
    }

    @Test
    fun `WORKING_MODE_VALUES contains all expected modes`() {
        assertTrue(YukiData.WORKING_MODE_VALUES.contains(YukiData.MODE_DEFAULT))
        assertTrue(YukiData.WORKING_MODE_VALUES.contains(YukiData.MODE_SHIZUKU_STOP))
        assertTrue(YukiData.WORKING_MODE_VALUES.contains(YukiData.MODE_OWNER_HIDE))
    }

    @Test
    fun `SORT constants are correct`() {
        assertEquals("name", YukiData.SORT_NAME)
        assertEquals("install", YukiData.SORT_INSTALL)
        assertEquals("update", YukiData.SORT_UPDATE)
    }

    @Test
    fun `FILTER constants are correct`() {
        assertEquals("filter_user_apps", YukiData.FILTER_USER_APPS)
        assertEquals("filter_system_apps", YukiData.FILTER_SYSTEM_APPS)
        assertEquals("filter_enabled_apps", YukiData.FILTER_ENABLED_APPS)
        assertEquals("filter_disabled_apps", YukiData.FILTER_DISABLED_APPS)
        assertEquals("filter_suspended_apps", YukiData.FILTER_SUSPENDED_APPS)
        assertEquals("filter_hidden_apps", YukiData.FILTER_HIDDEN_APPS)
        assertEquals("filter_stopped_apps", YukiData.FILTER_STOPPED_APPS)
        assertEquals("filter_uninstalled_apps", YukiData.FILTER_UNINSTALLED_APPS)
    }

    @Test
    fun `KEY constants are correct`() {
        assertEquals("package", YukiData.KEY_PACKAGE)
        assertEquals("tag", YukiData.KEY_TAG)
        assertEquals("frozen", YukiData.KEY_FROZEN)
    }

    @Test
    fun `add and remove checked apps go through room`() =
        runBlocking {
            assertFalse(YukiData.isChecked("com.example.pkg"))

            YukiData.addCheckedApp("com.example.pkg", tagId = 2)
            YukiData.flush()

            assertTrue(YukiData.isChecked("com.example.pkg"))
            assertEquals(1, db.checkedAppDao().loadAll().size)
            assertEquals(
                "2",
                db
                    .checkedAppDao()
                    .loadAll()
                    .single()
                    .tagIds,
            )

            YukiData.removeCheckedApp("com.example.pkg")
            YukiData.flush()

            assertFalse(YukiData.isChecked("com.example.pkg"))
            assertTrue(db.checkedAppDao().loadAll().isEmpty())
        }

    @Test
    fun `yuki's own package is never checked`() =
        runBlocking {
            val own = rgx.yuki.BuildConfig.APPLICATION_ID
            YukiData.addCheckedApp(own)
            YukiData.flush()

            assertFalse(YukiData.isChecked(own))
            assertTrue(db.checkedAppDao().loadAll().isEmpty())
        }

    @Test
    fun `tags are persisted to room`() =
        runBlocking {
            YukiData.tags.clear()
            YukiData.tags.add("Work" to 1)
            YukiData.saveTags()
            YukiData.flush()

            assertEquals(listOf(1), db.tagDao().loadAll().map { it.id })
            assertEquals(listOf("Work"), db.tagDao().loadAll().map { it.name })
        }

    @Test
    fun `optimistic boolean setters update the cache synchronously`() {
        YukiSettings.autoFreezeAfterLock = true
        assertTrue(YukiSettings.autoFreezeAfterLock)
        assertTrue(YukiSettings.settingsData.value.autoFreezeAfterLock)

        YukiSettings.grayscaleIcon = false
        assertFalse(YukiSettings.grayscaleIcon)
        assertFalse(YukiSettings.settingsData.value.grayscaleIcon)
    }

    @Test
    fun `optimistic string setters update the cache synchronously`() {
        YukiSettings.appTheme = YukiData.THEME_DARK
        assertEquals(YukiData.THEME_DARK, YukiSettings.appTheme)
        assertEquals(YukiData.THEME_DARK, YukiSettings.settingsData.value.appTheme)

        YukiSettings.tileAction = YukiData.ACTION_LOCK
        assertEquals(YukiData.ACTION_LOCK, YukiSettings.tileAction)
        assertEquals(YukiData.ACTION_LOCK, YukiSettings.settingsData.value.tileAction)
    }

    @Test
    fun `optimistic float setters update the cache synchronously`() {
        YukiSettings.homeFontSize = 20f
        assertEquals(20f, YukiSettings.homeFontSize, 0.001f)
        assertEquals(20f, YukiSettings.settingsData.value.homeFontSize, 0.001f)

        YukiSettings.autoFreezeDelay = 1.5f
        assertEquals(1.5f, YukiSettings.autoFreezeDelay, 0.001f)
        assertEquals(1.5f, YukiSettings.settingsData.value.autoFreezeDelay, 0.001f)
    }

    @Test
    fun `seedSettings replaces the synchronous cache`() {
        YukiSettings.seedSettings(
            SettingsData(
                sortBy = YukiData.SORT_SIZE,
                workingMode = YukiData.MODE_ISLAND_HIDE,
                homeFontSize = 22f,
                settingsMigratedFromSp = true,
            ),
        )

        assertEquals(YukiData.SORT_SIZE, YukiSettings.sortBy)
        assertEquals(YukiData.MODE_ISLAND_HIDE, YukiSettings.workingMode)
        assertEquals(22f, YukiSettings.homeFontSize, 0.001f)
        assertTrue(YukiSettings.settingsData.value.settingsMigratedFromSp)
    }

    @Test
    fun `snapshot lists are copy on write and stay mutable`() =
        runBlocking {
            YukiData.addCheckedApp("com.example.pkg", tagId = 1)
            YukiData.tags.clear()
            YukiData.tags.add("Work" to 1)

            assertTrue(YukiData.checkedList is CopyOnWriteArrayList<*>)
            assertTrue(YukiData.tags is CopyOnWriteArrayList<*>)

            // The UI keeps mutating the live lists; add/remove must still work and persist.
            YukiData.checkedList.add(YukiAppInfo("com.example.extra"))
            YukiData.removeCheckedApp("com.example.pkg")
            YukiData.flush()

            assertEquals(listOf("com.example.extra"), YukiData.checkedList.map { it.packageName })
            assertEquals(listOf("Work" to 1), YukiData.tags)
            assertEquals(listOf("com.example.extra"), db.checkedAppDao().loadAll().map { it.packageName })
        }
}
