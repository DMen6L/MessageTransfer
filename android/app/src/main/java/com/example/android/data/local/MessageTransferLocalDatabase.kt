package com.example.android.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [LocalUserEntity::class], version = 1, exportSchema = true)
abstract class MessageTransferLocalDatabase : RoomDatabase() {
    abstract fun localUserDao(): LocalUserDao

    companion object {
        private var instance: MessageTransferLocalDatabase? = null

        @Synchronized
        fun getInstance(context: Context): MessageTransferLocalDatabase =
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                MessageTransferLocalDatabase::class.java,
                "message_transfer_local.db",
            ).build().also { instance = it }
    }
}
