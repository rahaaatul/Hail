package rgx.yuki.utils

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(
    entities = [
        AppMetadataEntity::class,
        ActionEntity::class,
        ActionDependencyEntity::class,
        CheckedAppEntity::class,
        TagEntity::class,
        StateFlagEntity::class,
        ThemeSettingsEntity::class,
        FilterSettingsEntity::class,
        AppearanceSettingsEntity::class,
        SortProfileEntity::class,
        SortDirectionEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppMetadataDatabase : RoomDatabase() {
    abstract fun appMetadataDao(): AppMetadataDao

    abstract fun actionDao(): ActionDao

    abstract fun checkedAppDao(): CheckedAppDao

    abstract fun tagDao(): TagDao

    abstract fun stateFlagDao(): StateFlagDao

    abstract fun themeSettingsDao(): ThemeSettingsDao

    abstract fun filterSettingsDao(): FilterSettingsDao

    abstract fun appearanceSettingsDao(): AppearanceSettingsDao

    abstract fun sortSettingsDao(): SortSettingsDao
}
