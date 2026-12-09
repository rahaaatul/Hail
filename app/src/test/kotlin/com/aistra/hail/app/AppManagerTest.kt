package com.aistra.hail.app

import com.aistra.hail.BuildConfig
import com.aistra.hail.HailApp
import com.aistra.hail.utils.HPackages
import com.aistra.hail.utils.HShell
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

class AppManagerTest {
    private lateinit var mockApp: HailApp

    @Before
    fun setUp() {
        mockApp = mockk(relaxed = true)
        every { mockApp.packageManager } returns mockk(relaxed = true)
        HailApp.setAppForTest(mockApp)
        mockkObject(HailSettings)
        mockkObject(HPackages)
        mockkObject(HShell)
        every { HailSettings.freezeConfiguration } returns null
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `isAppFrozen returns true for STOP mode when app is stopped`() {
        every { HailSettings.freezeConfiguration } returns FreezeConfiguration(FreezeProvider.ROOT_SHELL, FreezeMode.FORCE_STOP)
        every { HPackages.isAppStopped("pkg") } returns true
        assertTrue(AppManager.isAppFrozen("pkg"))
    }

    @Test
    fun `isAppFrozen returns true for DISABLE mode when app is disabled`() {
        every { HailSettings.freezeConfiguration } returns FreezeConfiguration(FreezeProvider.ROOT_SHELL, FreezeMode.DISABLE)
        every { HPackages.isAppDisabled("pkg") } returns true
        assertTrue(AppManager.isAppFrozen("pkg"))
    }

    @Test
    fun `setAppFrozen returns false for own package`() {
        assertFalse(AppManager.setAppFrozen("com.aistra.hail", true))
    }

    @Test
    fun `setAppFrozen returns false when mode unknown`() {
        every { HailSettings.workingMode } returns "unknown_mode"
        assertFalse(AppManager.setAppFrozen("other.pkg", true))
    }

    @Test
    fun `uninstallApp returns false and starts delete intent when no handler matches`() {
        every { HailSettings.workingMode } returns HailData.MODE_DEFAULT
        val result = AppManager.uninstallApp("com.example.pkg")
        assertFalse(result.first)
    }

    @Test
    fun `reinstallApp returns false when mode not SU or SHIZUKU`() {
        every { HailSettings.workingMode } returns HailData.MODE_DEFAULT
        assertFalse(AppManager.reinstallApp("com.example.pkg").first)
    }

    @Test
    fun `execute returns 0 to null when mode not SU or SHIZUKU`() =
        runBlocking {
            every { HailSettings.workingMode } returns HailData.MODE_DEFAULT
            val (code, output) = AppManager.execute("some command")
            assertEquals(0, code)
            assertEquals(null, output)
        }

    @Test
    fun `root granted provider routes force stop without reading legacy mode`() {
        every { HailSettings.freezeConfiguration } returns
            FreezeConfiguration(FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER, FreezeMode.DISABLE)
        every { HShell.forceStopApp("pkg") } returns true

        assertTrue(AppManager.supportsForceStop)
        assertTrue(AppManager.forceStopApp("pkg"))
    }

    @Test
    fun `root granted provider routes uninstall without reading legacy mode`() {
        every { HailSettings.freezeConfiguration } returns
            FreezeConfiguration(FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER, FreezeMode.DISABLE)
        every { HShell.uninstallApp("pkg") } returns (true to null)

        assertEquals(true to null, AppManager.uninstallApp("pkg"))
    }

    @Test
    fun `root granted provider routes shell commands without reading legacy mode`() =
        runBlocking {
            every { HailSettings.freezeConfiguration } returns
                FreezeConfiguration(FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER, FreezeMode.DISABLE)
            every { HShell.execute("id", true) } returns (0 to "root")

            assertEquals(0 to "root", AppManager.execute("id"))
        }

    @Test
    fun `batchFreeze counts all successes`() {
        val result = AppManager.batchFreeze(true, listOf("a", "b")) { _, _ -> true }

        assertEquals(2, result.total)
        assertEquals(2, result.succeeded)
        assertTrue(result.failed.isEmpty())
        assertTrue(result.allSucceeded)
    }

    @Test
    fun `batchFreeze collects failed packages`() {
        val result = AppManager.batchFreeze(false, listOf("a", "b", "c")) { pkg, _ -> pkg != "b" }

        assertEquals(3, result.total)
        assertEquals(2, result.succeeded)
        assertEquals(listOf("b"), result.failed)
        assertFalse(result.allSucceeded)
    }

    @Test
    fun `batchFreeze reports total failure`() {
        val result = AppManager.batchFreeze(true, listOf("a")) { _, _ -> false }

        assertEquals(0, result.succeeded)
        assertEquals(listOf("a"), result.failed)
    }

    @Test
    fun `setListFrozen excludes own package from the batch`() {
        every { HailSettings.workingMode } returns HailData.MODE_DEFAULT

        val result = AppManager.setListFrozen(true, listOf(BuildConfig.APPLICATION_ID, "com.example.pkg"))

        assertEquals(1, result.total)
        assertEquals(0, result.succeeded)
        assertEquals(listOf("com.example.pkg"), result.failed)
    }
}
