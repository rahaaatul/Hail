package rgx.yuki.utils

import android.os.Build
import org.junit.Assert.assertEquals
import org.junit.Test

class YukiTargetTest {
    @Test
    fun `flags match SDK version comparisons`() {
        val sdk = Build.VERSION.SDK_INT
        assertEquals(sdk >= Build.VERSION_CODES.N, YukiTarget.N)
        assertEquals(sdk >= Build.VERSION_CODES.O, YukiTarget.O)
        assertEquals(sdk >= Build.VERSION_CODES.P, YukiTarget.P)
        assertEquals(sdk >= Build.VERSION_CODES.Q, YukiTarget.Q)
        assertEquals(sdk >= Build.VERSION_CODES.S, YukiTarget.S)
        assertEquals(sdk >= Build.VERSION_CODES.TIRAMISU, YukiTarget.T)
    }

    @Test
    fun `all flags are boolean`() {
        assertEquals(true, YukiTarget.N is Boolean)
        assertEquals(true, YukiTarget.O is Boolean)
        assertEquals(true, YukiTarget.P is Boolean)
        assertEquals(true, YukiTarget.Q is Boolean)
        assertEquals(true, YukiTarget.S is Boolean)
        assertEquals(true, YukiTarget.T is Boolean)
    }
}
