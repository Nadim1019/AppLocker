package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LockedAppDao {
  @Query("SELECT * FROM locked_apps ORDER BY appName ASC")
  fun observeLockedApps(): Flow<List<LockedAppEntity>>

  @Query("SELECT packageName FROM locked_apps")
  fun observeLockedPackageNames(): Flow<List<String>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(app: LockedAppEntity)

  @Query("DELETE FROM locked_apps WHERE packageName = :packageName")
  suspend fun deleteByPackageName(packageName: String)

  @Query("DELETE FROM locked_apps")
  suspend fun clearAll()
}
