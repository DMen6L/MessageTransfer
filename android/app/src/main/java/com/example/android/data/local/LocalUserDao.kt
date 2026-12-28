package com.example.android.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
abstract class LocalUserDao {
    /** A missing name can create a connection, but only a known name can rename one. */
    suspend fun saveConnection(accountId: String, displayName: String? = null) {
        require(accountId.isNotBlank()) { "A connection needs an account ID." }
        val name = displayName?.trim()?.takeIf { it.isNotEmpty() }
        val user = LocalUserEntity(accountId, name)
        if (name == null) {
            insertIfMissing(user)
        } else {
            saveNamedUser(user)
        }
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun insertIfMissing(user: LocalUserEntity)

    @Upsert
    protected abstract suspend fun saveNamedUser(user: LocalUserEntity)

    @Query("""
        SELECT * FROM local_users
        ORDER BY COALESCE(display_name, account_id) COLLATE NOCASE, account_id
    """)
    abstract fun observeConnections(): Flow<List<LocalUserEntity>>

    @Query("DELETE FROM local_users WHERE account_id = :accountId")
    abstract suspend fun removeConnection(accountId: String)
}
