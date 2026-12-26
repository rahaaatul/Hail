package rgx.yuki.utils

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey

@Entity(
    tableName = "sort_direction",
    primaryKeys = ["profileId", "field"],
    foreignKeys = [
        ForeignKey(
            entity = SortProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class SortDirectionEntity(
    val profileId: Int = 1,
    val field: String,
    val ascending: Boolean,
)
