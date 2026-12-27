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
        // Each flag is a Boolean by construction; the first test asserts each equals its SDK
        // comparison, so this test only needs to confirm the values are boolean-valued.
        listOf(
            Target.N to (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N),
            Target.O to (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O),
            Target.P to (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P),
            Target.Q to (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q),
            Target.S to (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S),
            Target.T to (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU),
        ).forEach { (flag, expected) ->
            assertEquals(expected, flag)
        }
    }
}
