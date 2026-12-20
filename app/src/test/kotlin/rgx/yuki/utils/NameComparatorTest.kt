package rgx.yuki.utils

import org.junit.Assert.assertEquals
import org.junit.Test
import rgx.yuki.YukiAppInfo

class NameComparatorTest {
    @Test
    fun `compare sorts pinned YukiAppInfo first`() {
        val pinned = YukiAppInfo("pkg.pinned", pinned = true)
        val unpinned = YukiAppInfo("pkg.unpinned", pinned = false)
        assertEquals(-1, NameComparator.compare(pinned, unpinned))
        assertEquals(1, NameComparator.compare(unpinned, pinned))
    }

    @Test
    fun `compare sorts YukiAppInfo by name when both same pinned state`() {
        val first = YukiAppInfo("pkg.b", pinned = false)
        val second = YukiAppInfo("pkg.a", pinned = false)
        assertEquals(1, NameComparator.compare(first, second))
        assertEquals(-1, NameComparator.compare(second, first))
        assertEquals(0, NameComparator.compare(first, first))
    }

    @Test
    fun `compare returns 0 for unrelated types`() {
        assertEquals(0, NameComparator.compare("string", 42))
    }

    @Test
    fun `compare equal YukiAppInfo returns 0`() {
        assertEquals(0, NameComparator.compare(YukiAppInfo("a"), YukiAppInfo("a")))
    }
}
