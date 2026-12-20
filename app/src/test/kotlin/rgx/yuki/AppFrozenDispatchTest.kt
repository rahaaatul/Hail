package rgx.yuki

import androidx.test.core.app.ApplicationProvider
import io.mockk.every
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import rgx.yuki.YukiApp
import rgx.yuki.utils.YukiDhizuku
import rgx.yuki.utils.YukiIsland
import rgx.yuki.utils.YukiPolicy
import rgx.yuki.utils.YukiShell
import rgx.yuki.utils.YukiShizuku

@RunWith(RobolectricTestRunner::class)
// Robolectric 4.18.1 defaults to targetSdk 36 whose android-all jar is cached in CI.
@Config(application = YukiApp::class)
class AppFrozenDispatchTest {
    private val packageName = "com.example.frozen"

    @Before
    fun setUp() {
        YukiApp.setAppForTest(ApplicationProvider.getApplicationContext<YukiApp>())
        mockkObject(YukiSettings)
        mockkObject(YukiShell)
        mockkObject(YukiShizuku)
        mockkObject(YukiPolicy)
        mockkObject(YukiDhizuku)
        mockkObject(YukiIsland)
        every { YukiShell.setAppSuspended(any(), any()) } returns true
        every { YukiShizuku.setAppSuspended(any(), any()) } returns true
        every { YukiPolicy.setAppSuspended(any(), any()) } returns true
        every { YukiDhizuku.setAppSuspended(any(), any()) } returns true
        every { YukiIsland.setAppSuspended(any(), any()) } returns true
        every { YukiShell.setAppDisabled(any(), any()) } returns true
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `SU suspend mode suspends through YukiShell`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_SU_SUSPEND

        assertTrue(AppFrozenDispatch.setAppFrozen(packageName, true))
        assertTrue(AppFrozenDispatch.setAppFrozen(packageName, false))

        verify(exactly = 1) { YukiShell.setAppSuspended(packageName, true) }
        verify(exactly = 1) { YukiShell.setAppSuspended(packageName, false) }
        verifyNoDisabledOrHiddenFallback()
    }

    @Test
    fun `Shizuku suspend mode suspends through YukiShizuku`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_SHIZUKU_SUSPEND

        assertTrue(AppFrozenDispatch.setAppFrozen(packageName, true))
        assertTrue(AppFrozenDispatch.setAppFrozen(packageName, false))

        verify(exactly = 1) { YukiShizuku.setAppSuspended(packageName, true) }
        verify(exactly = 1) { YukiShizuku.setAppSuspended(packageName, false) }
        verifyNoDisabledOrHiddenFallback()
    }

    @Test
    fun `Owner suspend mode suspends through YukiPolicy`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_OWNER_SUSPEND

        assertTrue(AppFrozenDispatch.setAppFrozen(packageName, true))
        assertTrue(AppFrozenDispatch.setAppFrozen(packageName, false))

        verify(exactly = 1) { YukiPolicy.setAppSuspended(packageName, true) }
        verify(exactly = 1) { YukiPolicy.setAppSuspended(packageName, false) }
        verifyNoDisabledOrHiddenFallback()
    }

    @Test
    fun `Dhizuku suspend mode suspends through YukiDhizuku`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_DHIZUKU_SUSPEND

        assertTrue(AppFrozenDispatch.setAppFrozen(packageName, true))
        assertTrue(AppFrozenDispatch.setAppFrozen(packageName, false))

        verify(exactly = 1) { YukiDhizuku.setAppSuspended(packageName, true) }
        verify(exactly = 1) { YukiDhizuku.setAppSuspended(packageName, false) }
        verifyNoDisabledOrHiddenFallback()
    }

    @Test
    fun `Island suspend mode suspends through YukiIsland`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_ISLAND_SUSPEND

        assertTrue(AppFrozenDispatch.setAppFrozen(packageName, true))
        assertTrue(AppFrozenDispatch.setAppFrozen(packageName, false))

        verify(exactly = 1) { YukiIsland.setAppSuspended(packageName, true) }
        verify(exactly = 1) { YukiIsland.setAppSuspended(packageName, false) }
        verifyNoDisabledOrHiddenFallback()
    }

    @Test
    fun `SU disable mode disables through YukiShell and never suspends`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_SU_DISABLE

        assertTrue(AppFrozenDispatch.setAppFrozen(packageName, true))

        verify(exactly = 1) { YukiShell.setAppDisabled(packageName, true) }
        verify(exactly = 0) {
            YukiShell.setAppSuspended(any(), any())
            YukiShizuku.setAppSuspended(any(), any())
            YukiPolicy.setAppSuspended(any(), any())
            YukiDhizuku.setAppSuspended(any(), any())
            YukiIsland.setAppSuspended(any(), any())
        }
    }

    private fun verifyNoDisabledOrHiddenFallback() {
        verify(exactly = 0) {
            YukiShell.setAppDisabled(any(), any())
            YukiShell.setAppHidden(any(), any())
            YukiShizuku.setAppDisabled(any(), any())
            YukiShizuku.setAppHidden(any(), any())
            YukiPolicy.setAppHidden(any(), any())
            YukiDhizuku.setAppHidden(any(), any())
            YukiIsland.setAppHidden(any(), any())
        }
    }
}
