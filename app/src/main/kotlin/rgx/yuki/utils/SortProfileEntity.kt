package rgx.yuki.utils

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "sort_profile")
data class SortProfileEntity(
    @PrimaryKey val id: Int = 1,
    val sortBy: String = "name",
)
