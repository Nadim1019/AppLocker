package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "intruder_events")
data class IntruderEventEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val targetPackageName: String,
  val targetAppName: String,
  val imagePath: String,
  val failedAttempts: Int,
  val timestamp: Long = System.currentTimeMillis(),
)
