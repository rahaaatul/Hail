package rgx.yuki.utils

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppearanceSettingsDao {
    @Query("SELECT * FROM appearance_settings WHERE id = 1 LIMIT 1")
    fun loadAppearanceSettings(): AppearanceSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertAppearanceSettings(settings: AppearanceSettingsEntity)

    @Query("SELECT * FROM appearance_settings WHERE id = 1 LIMIT 1")
    fun appearanceSettingsFlow(): Flow<AppearanceSettingsEntity>
}
