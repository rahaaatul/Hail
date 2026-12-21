package rgx.yuki.utils

import android.os.Build
import org.junit.Assert.assertEquals
import org.junit.Test

class TargetTest {
    @Test
    fun `flags match SDK version comparisons`() {
        val sdk = Build.VERSION.SDK_INT
        assertEquals(sdk >= Build.VERSION_CODES.N, Target.N)
        assertEquals(sdk >= Build.VERSION_CODES.O, Target.O)
        assertEquals(sdk >= Build.VERSION_CODES.P, Target.P)
        assertEquals(sdk >= Build.VERSION_CODES.Q, Target.Q)
        assertEquals(sdk >= Build.VERSION_CODES.S, Target.S)
        assertEquals(sdk >= Build.VERSION_CODES.TIRAMISU, Target.T)
    }

    @Test
    fun `all flags are boolean`() {
        assertEquals(true, Target.N is Boolean)
        assertEquals(true, Target.O is Boolean)
        assertEquals(true, Target.P is Boolean)
        assertEquals(true, Target.Q is Boolean)
        assertEquals(true, Target.S is Boolean)
        assertEquals(true, Target.T is Boolean)
    }
}
