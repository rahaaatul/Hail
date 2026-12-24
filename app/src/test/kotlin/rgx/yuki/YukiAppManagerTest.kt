package rgx.yuki

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import rgx.yuki.BuildConfig
import rgx.yuki.YukiApp
import rgx.yuki.utils.PackageState

class YukiAppManagerTest {
    private lateinit var mockApp: YukiApp

    @Before
    fun setUp() {
        mockApp = mockk(relaxed = true)
        every { mockApp.packageManager } returns mockk(relaxed = true)
        YukiApp.setAppForTest(mockApp)
        mockkObject(YukiSettings)
        mockkObject(PackageState)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `isAppFrozen returns true for STOP mode when app is stopped`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_DEFAULT + YukiData.STOP
        every { PackageState.isAppStopped("pkg") } returns true
        assertTrue(YukiAppManager.isAppFrozen("pkg"))
    }

    @Test
    fun `isAppFrozen returns true for DISABLE mode when app is disabled`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_DEFAULT + YukiData.DISABLE
        every { PackageState.isAppDisabled("pkg") } returns true
        assertTrue(YukiAppManager.isAppFrozen("pkg"))
    }

    @Test
    fun `setAppFrozen returns false for own package`() {
        assertFalse(YukiAppManager.setAppFrozen("rgx.yuki", true))
    }

    @Test
    fun `setAppFrozen returns false when mode unknown`() {
        every { YukiSettings.workingMode } returns "unknown_mode"
        assertFalse(YukiAppManager.setAppFrozen("other.pkg", true))
    }

    @Test
    fun `uninstallApp returns false and starts delete intent when no handler matches`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_DEFAULT
        val result = YukiAppManager.uninstallApp("com.example.pkg")
        assertFalse(result.first)
    }

    @Test
    fun `reinstallApp returns false when mode not SU or SHIZUKU`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_DEFAULT
        assertFalse(YukiAppManager.reinstallApp("com.example.pkg").first)
    }

    @Test
    fun `execute returns 0 to null when mode not SU or SHIZUKU`() =
        runBlocking {
            every { YukiSettings.workingMode } returns YukiData.MODE_DEFAULT
            val (code, output) = YukiAppManager.execute("some command")
            assertEquals(0, code)
            assertEquals(null, output)
        }

    @Test
    fun `batchFreeze counts all successes`() {
        val result = YukiAppManager.batchFreeze(true, listOf("a", "b")) { _, _ -> true }

        assertEquals(2, result.total)
        assertEquals(2, result.succeeded)
        assertTrue(result.failed.isEmpty())
        assertTrue(result.allSucceeded)
    }

    @Test
    fun `batchFreeze collects failed packages`() {
        val result = YukiAppManager.batchFreeze(false, listOf("a", "b", "c")) { pkg, _ -> pkg != "b" }

        assertEquals(3, result.total)
        assertEquals(2, result.succeeded)
        assertEquals(listOf("b"), result.failed)
        assertFalse(result.allSucceeded)
    }

    @Test
    fun `batchFreeze reports total failure`() {
        val result = YukiAppManager.batchFreeze(true, listOf("a")) { _, _ -> false }

        assertEquals(0, result.succeeded)
        assertEquals(listOf("a"), result.failed)
    }

    @Test
    fun `setListFrozen excludes own package from the batch`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_DEFAULT

        val result = YukiAppManager.setListFrozen(true, listOf(BuildConfig.APPLICATION_ID, "com.example.pkg"))

        assertEquals(1, result.total)
        assertEquals(0, result.succeeded)
        assertEquals(listOf("com.example.pkg"), result.failed)
    }
}
