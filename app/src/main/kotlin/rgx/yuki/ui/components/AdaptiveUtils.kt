package rgx.yuki.ui.components

import androidx.compose.material3.adaptive.WindowWidthSizeClass
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable

@Composable
fun isCompactWidth(): Boolean {
    val widthSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass.widthSizeClass
    return widthSizeClass == WindowWidthSizeClass.Compact
}
