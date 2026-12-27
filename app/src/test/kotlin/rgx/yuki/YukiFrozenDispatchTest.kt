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
import rgx.yuki.utils.DevicePolicy
import rgx.yuki.utils.DhizukuPolicy
import rgx.yuki.utils.IslandPolicy
import rgx.yuki.utils.ShellOperations
import rgx.yuki.utils.ShizukuPolicy

@RunWith(RobolectricTestRunner::class)
// Robolectric 4.18.1 defaults to targetSdk 36 whose android-all jar is cached in CI.
@Config(application = YukiApp::class)
class YukiFrozenDispatchTest {
    private val packageName = "com.example.frozen"

    @Before
    fun setUp() {
        YukiApp.setAppForTest(ApplicationProvider.getApplicationContext<YukiApp>())
        mockkObject(YukiSettings)
        mockkObject(ShellOperations)
        mockkObject(ShizukuPolicy)
        mockkObject(DevicePolicy)
        mockkObject(DhizukuPolicy)
        mockkObject(IslandPolicy)
        every { ShellOperations.setAppSuspended(any(), any()) } returns true
        every { ShizukuPolicy.setAppSuspended(any(), any()) } returns true
        every { DevicePolicy.setAppSuspended(any(), any()) } returns true
        every { DhizukuPolicy.setAppSuspended(any(), any()) } returns true
        every { IslandPolicy.setAppSuspended(any(), any()) } returns true
        every { ShellOperations.setAppDisabled(any(), any()) } returns true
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

        verify(exactly = 1) { ShellOperations.setAppSuspended(packageName, true) }
        verify(exactly = 1) { ShellOperations.setAppSuspended(packageName, false) }
        verifyNoDisabledOrHiddenFallback()
    }

    @Test
    fun `Shizuku suspend mode suspends through Shizuku`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_SHIZUKU_SUSPEND

        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, true))
        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, false))

        verify(exactly = 1) { ShizukuPolicy.setAppSuspended(packageName, true) }
        verify(exactly = 1) { ShizukuPolicy.setAppSuspended(packageName, false) }
        verifyNoDisabledOrHiddenFallback()
    }

    @Test
    fun `Owner suspend mode suspends through Policy`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_OWNER_SUSPEND

        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, true))
        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, false))

        verify(exactly = 1) { DevicePolicy.setAppSuspended(packageName, true) }
        verify(exactly = 1) { DevicePolicy.setAppSuspended(packageName, false) }
        verifyNoDisabledOrHiddenFallback()
    }

    @Test
    fun `Dhizuku suspend mode suspends through Dhizuku`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_DHIZUKU_SUSPEND

        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, true))
        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, false))

        verify(exactly = 1) { DhizukuPolicy.setAppSuspended(packageName, true) }
        verify(exactly = 1) { DhizukuPolicy.setAppSuspended(packageName, false) }
        verifyNoDisabledOrHiddenFallback()
    }

    @Test
    fun `Island suspend mode suspends through Island`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_ISLAND_SUSPEND

        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, true))
        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, false))

        verify(exactly = 1) { IslandPolicy.setAppSuspended(packageName, true) }
        verify(exactly = 1) { IslandPolicy.setAppSuspended(packageName, false) }
        verifyNoDisabledOrHiddenFallback()
    }

    @Test
    fun `SU disable mode disables through Shell and never suspends`() {
        every { YukiSettings.workingMode } returns YukiData.MODE_SU_DISABLE

        assertTrue(YukiFrozenDispatch.setAppFrozen(packageName, true))

        verify(exactly = 1) { ShellOperations.setAppDisabled(packageName, true) }
        verify(exactly = 0) {
            ShellOperations.setAppSuspended(any(), any())
            ShizukuPolicy.setAppSuspended(any(), any())
            DevicePolicy.setAppSuspended(any(), any())
            DhizukuPolicy.setAppSuspended(any(), any())
            IslandPolicy.setAppSuspended(any(), any())
        }
    }

    private fun verifyNoDisabledOrHiddenFallback() {
        verify(exactly = 0) {
            ShellOperations.setAppDisabled(any(), any())
            ShellOperations.setAppHidden(any(), any())
            ShizukuPolicy.setAppDisabled(any(), any())
            ShizukuPolicy.setAppHidden(any(), any())
            DevicePolicy.setAppHidden(any(), any())
            DhizukuPolicy.setAppHidden(any(), any())
            IslandPolicy.setAppHidden(any(), any())
        }
    }
}
