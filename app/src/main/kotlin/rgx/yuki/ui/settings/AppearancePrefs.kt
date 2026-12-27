package rgx.yuki.ui.settings

import androidx.compose.runtime.MutableState

data class AppearancePrefs(
    val iconPackValues: List<String>,
    val iconPackNames: Map<String, String>,
    val iconPack: MutableState<String>,
    val grayscaleIcon: MutableState<Boolean>,
    val hideSectionHeaders: MutableState<Boolean>,
    val compactIcon: MutableState<Boolean>,
    val synthesizeAdaptiveIcons: MutableState<Boolean>,
    val animationSpeed: MutableState<Int>,
)
