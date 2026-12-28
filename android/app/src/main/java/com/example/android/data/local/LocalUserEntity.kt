package com.example.android.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** A connected account identified by the same stable ID even when its name changes. */
@Entity(tableName = "local_users")
data class LocalUserEntity(
    @PrimaryKey @ColumnInfo(name = "account_id") val accountId: String,
    @ColumnInfo(name = "display_name") val displayName: String?,
) {
    val displayLabel: String
        get() = displayName ?: accountId
}
