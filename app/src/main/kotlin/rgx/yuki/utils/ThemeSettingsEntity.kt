package rgx.yuki.utils

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "theme_settings")
data class ThemeSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val themeSchemeIndex: Int = 0,
    val themePaletteIndex: Int = 0,
    val themeSeedColor: Long = 0L,
    val themeSpecVersion: Int = 1,
    val themeDynamic: Boolean = true,
    val themeContrastLevel: Int = 1,
    val themeAnimationSpeed: Int = 1,
)
