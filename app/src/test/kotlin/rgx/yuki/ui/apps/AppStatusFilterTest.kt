package rgx.yuki.ui.apps

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import rgx.yuki.YukiAppInfo

class AppStatusFilterTest {
    private val all =
        StatusFilter(
            enabled = true,
            disabled = true,
            suspended = true,
            hidden = true,
            stopped = true,
            uninstalled = true,
        )

    @Test
    fun `stopped but enabled app matches the enabled filter`() {
        val filter = StatusFilter(enabled = true, disabled = false, suspended = false, hidden = false, stopped = false, uninstalled = false)

        assertTrue(matchesStatusFilter(YukiAppInfo.State.STOPPED, enabled = true, isSystemApp = true, filter))
    }

    @Test
    fun `stopped but enabled app matches the stopped filter`() {
        val filter = StatusFilter(enabled = false, disabled = false, suspended = false, hidden = false, stopped = true, uninstalled = false)

        assertTrue(matchesStatusFilter(YukiAppInfo.State.STOPPED, enabled = true, isSystemApp = true, filter))
    }

    @Test
    fun `disabled app matches the disabled filter`() {
        val filter = StatusFilter(enabled = false, disabled = true, suspended = false, hidden = false, stopped = false, uninstalled = false)

        assertTrue(matchesStatusFilter(YukiAppInfo.State.DISABLED, enabled = false, isSystemApp = true, filter))
    }

    @Test
    fun `disabled app does not match the enabled filter`() {
        val filter = StatusFilter(enabled = true, disabled = false, suspended = false, hidden = false, stopped = false, uninstalled = false)

        assertFalse(matchesStatusFilter(YukiAppInfo.State.DISABLED, enabled = false, isSystemApp = true, filter))
    }

    @Test
    fun `suspended and enabled app matches the enabled filter`() {
        val filter = StatusFilter(enabled = true, disabled = false, suspended = false, hidden = false, stopped = false, uninstalled = false)

        assertTrue(matchesStatusFilter(YukiAppInfo.State.SUSPENDED, enabled = true, isSystemApp = true, filter))
    }

    @Test
    fun `suspended and enabled app matches the suspended filter`() {
        val filter = StatusFilter(enabled = false, disabled = false, suspended = true, hidden = false, stopped = false, uninstalled = false)

        assertTrue(matchesStatusFilter(YukiAppInfo.State.SUSPENDED, enabled = true, isSystemApp = true, filter))
    }

    @Test
    fun `hidden and enabled app matches the enabled filter`() {
        val filter = StatusFilter(enabled = true, disabled = false, suspended = false, hidden = false, stopped = false, uninstalled = false)

        assertTrue(matchesStatusFilter(YukiAppInfo.State.HIDDEN, enabled = true, isSystemApp = true, filter))
    }

    @Test
    fun `hidden and enabled app matches the hidden filter`() {
        val filter = StatusFilter(enabled = false, disabled = false, suspended = false, hidden = true, stopped = false, uninstalled = false)

        assertTrue(matchesStatusFilter(YukiAppInfo.State.HIDDEN, enabled = true, isSystemApp = true, filter))
    }

    @Test
    fun `uninstalled system app matches only the uninstalled filter`() {
        val uninstalled = StatusFilter(enabled = false, disabled = false, suspended = false, hidden = false, stopped = false, uninstalled = true)
        val enabled = StatusFilter(enabled = true, disabled = false, suspended = false, hidden = false, stopped = false, uninstalled = false)
        val disabled = StatusFilter(enabled = false, disabled = true, suspended = false, hidden = false, stopped = false, uninstalled = false)

        assertTrue(matchesStatusFilter(YukiAppInfo.State.UNINSTALLED, enabled = true, isSystemApp = true, uninstalled))
        assertFalse(matchesStatusFilter(YukiAppInfo.State.UNINSTALLED, enabled = true, isSystemApp = true, enabled))
        assertFalse(matchesStatusFilter(YukiAppInfo.State.UNINSTALLED, enabled = true, isSystemApp = true, disabled))
    }

    @Test
    fun `uninstalled user app is hidden even with the uninstalled filter`() {
        val uninstalled = StatusFilter(enabled = false, disabled = false, suspended = false, hidden = false, stopped = false, uninstalled = true)

        assertFalse(matchesStatusFilter(YukiAppInfo.State.UNINSTALLED, enabled = true, isSystemApp = false, uninstalled))
    }

    @Test
    fun `not found app matches no filter`() {
        assertFalse(matchesStatusFilter(YukiAppInfo.State.NOT_FOUND, enabled = true, isSystemApp = true, all))
    }

    @Test
    fun `null status matches any filter`() {
        val stopped = StatusFilter(enabled = false, disabled = false, suspended = false, hidden = false, stopped = true, uninstalled = false)
        val none = StatusFilter(enabled = false, disabled = false, suspended = false, hidden = false, stopped = false, uninstalled = false)

        assertTrue(matchesStatusFilter(null, enabled = true, isSystemApp = true, stopped))
        assertTrue(matchesStatusFilter(null, enabled = true, isSystemApp = true, none))
    }

    @Test
    fun `unknown status matches any filter`() {
        val stopped = StatusFilter(enabled = false, disabled = false, suspended = false, hidden = false, stopped = true, uninstalled = false)
        val none = StatusFilter(enabled = false, disabled = false, suspended = false, hidden = false, stopped = false, uninstalled = false)

        assertTrue(matchesStatusFilter(YukiAppInfo.State.UNKNOWN, enabled = true, isSystemApp = true, stopped))
        assertTrue(matchesStatusFilter(YukiAppInfo.State.UNKNOWN, enabled = true, isSystemApp = true, none))
    }

    @Test
    fun `no filter selected hides every known state`() {
        val none = StatusFilter(enabled = false, disabled = false, suspended = false, hidden = false, stopped = false, uninstalled = false)

        assertFalse(matchesStatusFilter(YukiAppInfo.State.ENABLED, enabled = true, isSystemApp = true, none))
        assertFalse(matchesStatusFilter(YukiAppInfo.State.STOPPED, enabled = true, isSystemApp = true, none))
        assertFalse(matchesStatusFilter(YukiAppInfo.State.UNINSTALLED, enabled = false, isSystemApp = true, none))
    }
}
