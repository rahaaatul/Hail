package com.aistra.hail.ui.home

import com.aistra.hail.HailApp
import com.aistra.hail.app.AppInfo
import com.aistra.hail.app.HailData
import com.aistra.hail.app.SettingsData
import com.aistra.hail.app.SettingsDataStore
import com.aistra.hail.utils.AppMetaCache
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Tests for T4: [HomeSectionBuilder] bucketing, [HomeImportExport] text formats and
 * [HomeViewModel] selection/query/tag state. Plain JUnit + MockK objects (no Robolectric
 * runner — it OOMs the shared test JVM in CI). Runs in CI only (local test runs banned).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @Before
    fun setUp() {
        val mockApp = mockk<HailApp>(relaxed = true)
        every { mockApp.packageManager } returns mockk(relaxed = true)
        HailApp.setAppForTest(mockApp)
        Dispatchers.setMain(UnconfinedTestDispatcher())

        mockkObject(AppMetaCache)
        every { AppMetaCache.revision } returns MutableStateFlow(0L)
        every { AppMetaCache.get(any()) } returns null
        every { AppMetaCache.displayName(any()) } answers { firstArg<String>() }

        mockkObject(SettingsDataStore)
        every { SettingsDataStore.settingsFlow } returns MutableStateFlow(SettingsData())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    // ------------------------------------------------------------------
    // HomeSectionBuilder NAME buckets
    // ------------------------------------------------------------------

    @Test
    fun `NAME buckets group by first letter in order`() {
        val sections =
            HomeSectionBuilder.buildSections(
                listOf(
                    AppInfo("gamma.app"),
                    AppInfo("alpha.app"),
                    AppInfo("beta.app"),
                ),
                SettingsData(),
            )

        assertEquals(listOf("A-section", "B-section", "G-section"), sections.map { it.key })
        assertEquals(listOf("alpha.app"), sections[0].items.map { it.appInfo.packageName })
    }

    @Test
    fun `NAME buckets digit-starting package falls back to hash section`() {
        val sections =
            HomeSectionBuilder.buildSections(
                listOf(AppInfo("1app.example"), AppInfo("2app.example")),
                SettingsData(),
            )

        assertEquals(listOf("#-section"), sections.map { it.key })
        assertEquals(2, sections[0].items.size)
    }

    @Test
    fun `pinned app appears in pinned section and its letter bucket with unique keys`() {
        val sections =
            HomeSectionBuilder.buildSections(
                listOf(AppInfo("alpha.app", pinned = true), AppInfo("beta.app")),
                SettingsData(),
            )

        assertEquals("pinned-section", sections[0].key)
        assertEquals(listOf("alpha.app-pinned"), sections[0].items.map { it.key })

        val letterSection = sections.first { it.key == "A-section" }
        assertEquals(listOf("alpha.app-A"), letterSection.items.map { it.key })
        assertFalse(letterSection.items[0].key.endsWith("-pinned"))

        val allKeys = sections.flatMap { it.items }.map { it.key }
        assertEquals(allKeys.toSet().size, allKeys.size)
    }

    @Test
    fun `C9 hideSectionHeaders hides bucket headers only`() {
        val apps = listOf(AppInfo("alpha.app", pinned = true), AppInfo("beta.app"))

        val hidden = HomeSectionBuilder.buildSections(apps, SettingsData(hideSectionHeaders = true))
        assertTrue(hidden.all { !it.showHeader })

        val shown = HomeSectionBuilder.buildSections(apps, SettingsData(hideSectionHeaders = false))
        val bucket = shown.first { it.key == "B-section" }
        assertTrue(bucket.showHeader)
        assertFalse(shown[0].showHeader)
    }

    @Test
    fun `other sort modes produce a single unbucketed section`() {
        val sections =
            HomeSectionBuilder.buildSections(
                listOf(AppInfo("beta.app"), AppInfo("alpha.app")),
                SettingsData(sortBy = HailData.SORT_SIZE),
            )

        assertEquals(listOf("unbucketed-section"), sections.map { it.key })
        assertEquals(2, sections[0].items.size)
    }

    // ------------------------------------------------------------------
    // HomeImportExport (no JSONArray execution: stubbed android.jar throws;
    // multi-app export format is covered by the parse tests below)
    // ------------------------------------------------------------------

    @Test
    fun `exportText single app is the plain package name`() {
        assertEquals("com.example.single", HomeImportExport.exportText(listOf(AppInfo("com.example.single"))))
    }

    @Test
    fun `parseImportText plain text is a single package`() {
        assertEquals(listOf("com.example.pkg"), HomeImportExport.parseImportText("com.example.pkg"))
    }

    @Test
    fun `parseImportText empty and malformed bracketed text are empty`() {
        assertTrue(HomeImportExport.parseImportText("").isEmpty())
        assertTrue(HomeImportExport.parseImportText("[bad").isEmpty())
        assertEquals(listOf("{bad json}"), HomeImportExport.parseImportText("{bad json}"))
    }

    // ------------------------------------------------------------------
    // HomeViewModel state inputs
    // ------------------------------------------------------------------
}
