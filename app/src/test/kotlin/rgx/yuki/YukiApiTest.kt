package rgx.yuki

import android.content.Intent
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test
import rgx.yuki.BuildConfig
import rgx.yuki.YukiApi
import rgx.yuki.YukiApi.addTag
import rgx.yuki.YukiData

class YukiApiTest {
    @Test
    fun `action constants are non-empty and prefixed with applicationId`() {
        assertEquals("${BuildConfig.APPLICATION_ID}.action.LAUNCH", YukiApi.ACTION_LAUNCH)
        assertEquals("${BuildConfig.APPLICATION_ID}.action.FREEZE", YukiApi.ACTION_FREEZE)
        assertEquals("${BuildConfig.APPLICATION_ID}.action.UNFREEZE", YukiApi.ACTION_UNFREEZE)
        assertEquals("${BuildConfig.APPLICATION_ID}.action.FREEZE_ALL", YukiApi.ACTION_FREEZE_ALL)
        assertEquals("${BuildConfig.APPLICATION_ID}.action.UNFREEZE_ALL", YukiApi.ACTION_UNFREEZE_ALL)
        assertEquals("${BuildConfig.APPLICATION_ID}.action.LOCK", YukiApi.ACTION_LOCK)
    }

    @Test
    fun `getIntentForTag creates intent with tag`() {
        val intent = mockk<Intent>(relaxed = true)
        intent.addTag("mytag")
        verify { intent.putExtra(YukiData.KEY_TAG, "mytag") }
    }
}
