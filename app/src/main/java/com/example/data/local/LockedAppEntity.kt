package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "locked_apps")
data class LockedAppEntity(
  @PrimaryKey val packageName: String,
  val appName: String,
  val isSystemApp: Boolean,
  val lockedAtTimestamp: Long = System.currentTimeMillis(),
)
