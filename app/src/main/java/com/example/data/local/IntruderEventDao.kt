package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface IntruderEventDao {
  @Query("SELECT * FROM intruder_events ORDER BY timestamp DESC")
  fun observeAllEvents(): Flow<List<IntruderEventEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(event: IntruderEventEntity)

  @Query("DELETE FROM intruder_events WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM intruder_events")
  suspend fun clearAll()
}
