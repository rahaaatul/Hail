package rgx.yuki.utils

import android.content.Intent
import android.content.pm.ApplicationInfo
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import rgx.yuki.YukiApp
import rgx.yuki.YukiAppManager
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings
import rgx.yuki.utils.BatchResult

class AppActionsTest {
    @Before
    fun setUp() {
        val mockApp = mockk<YukiApp>(relaxed = true)
        every { mockApp.packageManager } returns mockk(relaxed = true)
        every { mockApp.getString(any(), any()) } returns "msg"
        every { mockApp.getString(any()) } returns "msg"
        YukiApp.setAppForTest(mockApp)

        mockkObject(YukiSettings)
        mockkObject(YukiAppManager)
        mockkObject(Packages)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `ensureUnfrozen returns failure when package not found`() =
        runTest {
            every { YukiAppManager.isAppFrozen("missing") } returns false
            every { Packages.getApplicationInfoOrNull("missing") } returns null
            every { Packages.getApplicationInfoOrNull("missing", any()) } returns null
            every { Packages.getApplicationInfoOrNull(any()) } returns null
            every { Packages.getApplicationInfoOrNull(any(), any()) } returns null

            val result = AppActions.ensureUnfrozen("missing")

            assertTrue(result.isFailure)
        }

    @Test
    fun `ensureUnfrozen returns failure when unfreeze fails`() =
        runTest {
            val pkg = "com.example.test"
            every { Packages.getApplicationInfoOrNull(pkg) } returns mockk<ApplicationInfo>()
            every { YukiAppManager.isAppFrozen(pkg) } returns true
            coEvery { YukiAppManager.setAppFrozen(pkg, false) } returns false

            val result = AppActions.ensureUnfrozen(pkg)

            assertTrue(result.isFailure)
        }

    @Test
    fun `ensureUnfrozen returns success when already unfrozen`() =
        runTest {
            val pkg = "com.example.test"
            every { Packages.getApplicationInfoOrNull(pkg) } returns mockk<ApplicationInfo>()
            every { YukiAppManager.isAppFrozen(pkg) } returns false

            val result = AppActions.ensureUnfrozen(pkg)

            assertTrue(result.isSuccess)
        }

    @Test
    fun `freezePackages returns the batch result of setListFrozen`() =
        runTest {
            val pkg = "com.example.test"
            val batch = BatchResult(total = 1, succeeded = 1, failed = emptyList())
            every { YukiAppManager.setListFrozen(true, listOf(pkg)) } returns batch

            val result = AppActions.freezePackages(true, listOf(pkg))

            assertEquals(batch, result.getOrThrow())
        }

    @Test
    fun `freezePackages reports partial failure`() =
        runTest {
            val packages = listOf("a", "b")
            every { YukiAppManager.setListFrozen(false, packages) } returns
                BatchResult(total = 2, succeeded = 1, failed = listOf("b"))

            val result = AppActions.freezePackages(false, packages).getOrThrow()

            assertEquals(1, result.succeeded)
            assertEquals(listOf("b"), result.failed)
            assertEquals(2, result.total)
        }

    @Test
    fun `freezePackages returns failure when setListFrozen throws`() =
        runTest {
            every { YukiAppManager.setListFrozen(true, listOf("a")) } throws IllegalStateException("denied")

            val result = AppActions.freezePackages(true, listOf("a"))

            assertTrue(result.isFailure)
        }

    @Test
    fun `getLaunchIntent returns failure when no launch intent found`() =
        runTest {
            every { YukiSettings.workingMode } returns YukiData.MODE_DEFAULT
            every { YukiApp.app.packageManager.getLaunchIntentForPackage("missing") } returns null

            val result = AppActions.getLaunchIntent("missing")

            assertTrue(result.isFailure)
        }

    @Test
    fun `getLaunchIntent returns intent when available`() =
        runTest {
            every { YukiSettings.workingMode } returns YukiData.MODE_DEFAULT
            val intent = mockk<Intent>(relaxed = true)
            every { YukiApp.app.packageManager.getLaunchIntentForPackage("com.example.test") } returns intent
            every { YukiApp.app.setAutoFreezeService() } returns Unit
            every { intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) } returns intent

            val result = AppActions.getLaunchIntent("com.example.test")

            assertTrue(result.isSuccess)
            assertEquals(intent, result.getOrThrow())
        }
}
