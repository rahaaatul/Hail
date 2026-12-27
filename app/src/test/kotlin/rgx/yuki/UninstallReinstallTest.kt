package rgx.yuki

import android.content.Context
import androidx.room3.Room
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import rgx.yuki.YukiApp
import rgx.yuki.utils.AppMetaCache
import rgx.yuki.utils.AppMetaStore
import rgx.yuki.utils.AppMetadataDatabase

@RunWith(RobolectricTestRunner::class)
@Config(application = YukiApp::class)
class UninstallReinstallTest {
    private lateinit var context: Context
    private lateinit var db: AppMetadataDatabase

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
    }

    @After
    fun tearDown() {
        AppMetaCache.useDatabaseForTest(null)
        db.close()
    }

    @Test
    fun `checked app survives a metadata rebuild`() =
        runBlocking {
            YukiData.addCheckedApp("com.example.pkg", tagId = 1)
            YukiData.flush()
            assertEquals(1, db.checkedAppDao().loadAll().size)

            AppMetaStore.clearAndRebuild().join()

            // Rebuilding app_metadata must not touch checked_apps: the checked/tag state is the
            // restore state and has to survive an uninstall/reinstall.
            assertTrue(YukiData.isChecked("com.example.pkg"))
            assertEquals(1, db.checkedAppDao().loadAll().size)
            assertTrue(db.appMetadataDao().loadAll().isNotEmpty())
        }

    @Test
    fun `checked app stays checked across a snapshot reload`() =
        runBlocking {
            YukiData.addCheckedApp("com.example.pkg", tagId = 1)
            YukiData.flush()

            YukiDataStore.resetSnapshotForTest()

            assertTrue(YukiData.isChecked("com.example.pkg"))
        }
}
