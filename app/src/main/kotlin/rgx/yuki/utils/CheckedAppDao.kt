package rgx.yuki.utils

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert

@Dao
interface CheckedAppDao {
    @Query("SELECT * FROM checked_apps")
    fun loadAll(): List<CheckedAppEntity>

    @Upsert
    fun upsertAll(apps: List<CheckedAppEntity>)

    @Upsert
    fun upsert(app: CheckedAppEntity)

    @Query("UPDATE checked_apps SET pinned = :pinned WHERE packageName = :packageName")
    fun updatePinned(
        packageName: String,
        pinned: Boolean,
    ): Int

    @Query("DELETE FROM checked_apps WHERE packageName = :packageName")
    fun deleteApp(packageName: String): Int

    @Query("UPDATE checked_apps SET tagIds = :tagIds WHERE packageName = :packageName")
    fun updateTagIds(
        packageName: String,
        tagIds: String,
    ): Int

    @Query("DELETE FROM checked_apps")
    fun deleteAll()

    @Transaction
    fun replaceAll(apps: List<CheckedAppEntity>) {
        deleteAll()
        upsertAll(apps)
    }
}
