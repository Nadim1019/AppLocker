package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [LockedAppEntity::class, IntruderEventEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class AppLockerDatabase : RoomDatabase() {
  abstract fun lockedAppDao(): LockedAppDao

  abstract fun intruderEventDao(): IntruderEventDao

  companion object {
    @Volatile private var instance: AppLockerDatabase? = null

    fun getInstance(context: Context): AppLockerDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                AppLockerDatabase::class.java,
                "applocker_vault.db",
              )
              .build()
              .also { instance = it }
        }
    }
  }
}
