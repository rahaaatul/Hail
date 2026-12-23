package rgx.yuki.ui.components

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowWidthSizeClass

@Composable
fun isCompactWidth(): Boolean {
    val widthClass = currentWindowAdaptiveInfoV2().windowSizeClass.windowWidthSizeClass
    return widthClass == WindowWidthSizeClass.COMPACT
}
