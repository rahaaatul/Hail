package rgx.yuki.utils

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FilterSettingsDao {
    @Query("SELECT * FROM filter_settings WHERE id = 1 LIMIT 1")
    fun loadFilterSettings(): FilterSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertFilterSettings(settings: FilterSettingsEntity)

    @Query("SELECT * FROM filter_settings WHERE id = 1 LIMIT 1")
    fun filterSettingsFlow(): Flow<FilterSettingsEntity>
}
