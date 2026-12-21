@file:OptIn(androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi::class)

package rgx.yuki.ui.components

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.WindowAdaptiveInfo
import androidx.compose.runtime.Composable

@Composable
fun isCompactWidth(): Boolean {
    val info: WindowAdaptiveInfo = currentWindowAdaptiveInfo()
    return info.windowSizeClass.widthSizeClass ==
        androidx.compose.material3.adaptive.layout.WindowWidthSizeClass.COMPACT
}
