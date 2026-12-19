package com.aistra.hail.ui.settings

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class GeneralFragmentStructureTest {
    private fun generalFragmentSource(): String {
        val candidates =
            listOf(
                File("src/main/kotlin/com/aistra/hail/ui/settings/GeneralFragment.kt"),
                File("app/src/main/kotlin/com/aistra/hail/ui/settings/GeneralFragment.kt"),
            )
        val source = candidates.firstOrNull(File::isFile)
        require(source != null) { "Could not locate GeneralFragment.kt" }
        return source.readText()
    }

    @Test
    fun `provider row is registered as a lazy item`() {
        val source = generalFragmentSource()

        assertTrue(
            "WorkingModeProviderRow must be invoked inside item {}",
            Regex("item\\s*\\{\\s*WorkingModeProviderRow\\(").containsMatchIn(source),
        )
    }

    @Test
    fun `mode row is registered as a lazy item`() {
        val source = generalFragmentSource()

        assertTrue(
            "WorkingModeModeRow must be invoked inside item {}",
            Regex("item\\s*\\{\\s*WorkingModeModeRow\\(").containsMatchIn(source),
        )
    }
}
