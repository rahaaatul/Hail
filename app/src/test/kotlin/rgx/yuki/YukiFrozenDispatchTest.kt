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
import rgx.yuki.utils.Dhizuku
import rgx.yuki.utils.Island
import rgx.yuki.utils.Policy
import rgx.yuki.utils.Shell
import rgx.yuki.utils.Shizuku

@RunWith(RobolectricTestRunner::class)
// Robolectric 4.18.1 defaults to targetSdk 36 whose android-all jar is cached in CI.
@Config(application = YukiApp::class)
class YukiFrozenDispatchTest {
    private val packageName = "com.example.frozen"

    @Before
    fun setUp() {
        YukiApp.setAppForTest(ApplicationProvider.getApplicationContext<YukiApp>())
        mockkObject(YukiSettings)
        mockkObject(Shell)
        mockkObject(Shizuku)
        mockkObject(Policy)
        mockkObject(Dhizuku)
        mockkObject(Island)
        every { Shell.setAppSuspended(any(), any()) } returns true
        every { Shizuku.setAppSuspended(any(), any()) } returns true
        every { Policy.setAppSuspended(any(), any()) } returns true
        every { Dhizuku.setAppSuspended(any(), any()) } returns true
        every { Island.setAppSuspended(any(), any()) } returns true
        every { Shell.setAppDisabled(any(), any()) } returns true
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `SU suspend mode suspends through Shell`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_SU_SUSPEND

        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, true))
        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, false))

        verify(exactly = 1) { Shell.setAppSuspended(packageName, true) }
        verify(exactly = 1) { Shell.setAppSuspended(packageName, false) }
        verifyNoDisabledOrHiddenFallback()
    }

    @Test
    fun `Shizuku suspend mode suspends through Shizuku`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_SHIZUKU_SUSPEND

        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, true))
        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, false))

        verify(exactly = 1) { Shizuku.setAppSuspended(packageName, true) }
        verify(exactly = 1) { Shizuku.setAppSuspended(packageName, false) }
        verifyNoDisabledOrHiddenFallback()
    }

    @Test
    fun `Owner suspend mode suspends through Policy`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_OWNER_SUSPEND

        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, true))
        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, false))

        verify(exactly = 1) { Policy.setAppSuspended(packageName, true) }
        verify(exactly = 1) { Policy.setAppSuspended(packageName, false) }
        verifyNoDisabledOrHiddenFallback()
    }

    @Test
    fun `Dhizuku suspend mode suspends through Dhizuku`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_DHIZUKU_SUSPEND

        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, true))
        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, false))

        verify(exactly = 1) { Dhizuku.setAppSuspended(packageName, true) }
        verify(exactly = 1) { Dhizuku.setAppSuspended(packageName, false) }
        verifyNoDisabledOrHiddenFallback()
    }

    @Test
    fun `Island suspend mode suspends through Island`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_ISLAND_SUSPEND

        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, true))
        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, false))

        verify(exactly = 1) { Island.setAppSuspended(packageName, true) }
        verify(exactly = 1) { Island.setAppSuspended(packageName, false) }
        verifyNoDisabledOrHiddenFallback()
    }

    @Test
    fun `SU disable mode disables through Shell and never suspends`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_SU_DISABLE

        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, true))

        verify(exactly = 1) { Shell.setAppDisabled(packageName, true) }
        verify(exactly = 0) {
            Shell.setAppSuspended(any(), any())
            Shizuku.setAppSuspended(any(), any())
            Policy.setAppSuspended(any(), any())
            Dhizuku.setAppSuspended(any(), any())
            Island.setAppSuspended(any(), any())
        }
    }

    private fun verifyNoDisabledOrHiddenFallback() {
        verify(exactly = 0) {
            Shell.setAppDisabled(any(), any())
            Shell.setAppHidden(any(), any())
            Shizuku.setAppDisabled(any(), any())
            Shizuku.setAppHidden(any(), any())
            Policy.setAppHidden(any(), any())
            Dhizuku.setAppHidden(any(), any())
            Island.setAppHidden(any(), any())
        }
    }
}
