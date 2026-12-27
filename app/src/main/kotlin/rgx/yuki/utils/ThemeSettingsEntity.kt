package rgx.yuki.utils

import androidx.room3.Entity
import androidx.room3.PrimaryKey

private const val DEFAULT_THEME_SCHEME_INDEX = 9
private const val DEFAULT_THEME_PALETTE_INDEX = 13
private const val DEFAULT_THEME_SPEC_VERSION = 2

@Entity(tableName = "theme_settings")
data class ThemeSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val themeSchemeIndex: Int = DEFAULT_THEME_SCHEME_INDEX,
    val themePaletteIndex: Int = DEFAULT_THEME_PALETTE_INDEX,
    val themeSeedColor: Long = 0L,
    val themeSpecVersion: Int = DEFAULT_THEME_SPEC_VERSION,
    val themeDynamic: Boolean = true,
    val themeContrastLevel: Int = 1,
    val themeAnimationSpeed: Int = 2,
)
