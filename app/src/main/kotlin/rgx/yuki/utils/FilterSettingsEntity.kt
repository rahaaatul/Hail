package rgx.yuki.utils

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "filter_settings")
data class FilterSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val filterUserApps: Boolean = true,
    val filterSystemApps: Boolean = false,
    val filterEnabledApps: Boolean = true,
    val filterDisabledApps: Boolean = true,
    val filterSuspendedApps: Boolean = true,
    val filterHiddenApps: Boolean = true,
    val filterStoppedApps: Boolean = true,
    val filterUninstalledApps: Boolean = false,
)
