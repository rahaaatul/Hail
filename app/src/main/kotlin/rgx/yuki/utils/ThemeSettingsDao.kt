package rgx.yuki.utils

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ThemeSettingsDao {
    @Query("SELECT * FROM theme_settings WHERE id = 1 LIMIT 1")
    fun loadThemeSettings(): ThemeSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertThemeSettings(settings: ThemeSettingsEntity)

    @Query("SELECT * FROM theme_settings WHERE id = 1 LIMIT 1")
    fun themeSettingsFlow(): Flow<ThemeSettingsEntity>
}
