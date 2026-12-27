package rgx.yuki.utils

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SortSettingsDao {
    @Query("SELECT * FROM sort_profile WHERE id = 1 LIMIT 1")
    fun loadSortProfile(): SortProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertSortProfile(profile: SortProfileEntity)

    @Query("SELECT field, ascending FROM sort_direction WHERE profileId = :profileId ORDER BY field")
    fun loadSortDirections(profileId: Int): List<SortDirectionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertAllSortDirections(directions: List<SortDirectionEntity>)

    @Query("DELETE FROM sort_direction WHERE profileId = :profileId")
    fun deleteAllSortDirections(profileId: Int)

    @Query("SELECT * FROM sort_profile WHERE id = 1 LIMIT 1")
    fun sortProfileFlow(): Flow<SortProfileEntity>

    @Query("SELECT field, ascending FROM sort_direction WHERE profileId = :profileId ORDER BY field")
    fun sortDirectionsFlow(profileId: Int): Flow<List<SortDirectionEntity>>
}
