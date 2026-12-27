package rgx.yuki.utils

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "appearance_settings")
data class AppearanceSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val appTheme: String = "follow_system",
    val iconPack: String = "none",
    val grayscaleIcon: Boolean = true,
    val hideSectionHeaders: Boolean = false,
    val compactIcon: Boolean = false,
    val synthesizeAdaptiveIcons: Boolean = false,
    val homeFontSize: Float = 14f,
    val workingMode: String = "default",
    val biometricLogin: Boolean = false,
    val tileAction: String = "auto_freeze_after_lock",
    val dynamicShortcutAction: String = "none",
    val autoFreezeAfterLock: Boolean = false,
    val autoFreezeDelay: Float = 0f,
    val skipWhileCharging: Boolean = false,
    val skipForegroundApp: Boolean = false,
    val skipNotifyingApp: Boolean = false,
    val settingsMigratedFromSp: Boolean = false,
    val fuzzySearch: Boolean = false,
    val nineKeySearch: Boolean = false,
    val font: String = "system",
)
