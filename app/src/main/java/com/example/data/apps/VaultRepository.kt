package com.example.data.apps

import com.example.data.local.IntruderEventDao
import com.example.data.local.IntruderEventEntity
import com.example.data.local.LockedAppDao
import com.example.data.local.LockedAppEntity
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class VaultRepository(
  private val lockedAppDao: LockedAppDao,
  private val intruderEventDao: IntruderEventDao,
) {
  val lockedApps: Flow<List<LockedAppEntity>> = lockedAppDao.observeLockedApps()
  val lockedPackageNames: Flow<List<String>> = lockedAppDao.observeLockedPackageNames()
  val intruderEvents: Flow<List<IntruderEventEntity>> = intruderEventDao.observeAllEvents()

  suspend fun setAppLocked(
    packageName: String,
    appName: String,
    isSystemApp: Boolean,
    locked: Boolean,
  ) {
    if (locked) {
      lockedAppDao.upsert(
        LockedAppEntity(
          packageName = packageName,
          appName = appName,
          isSystemApp = isSystemApp,
        )
      )
    } else {
      lockedAppDao.deleteByPackageName(packageName)
    }
  }

  suspend fun recordIntruderEvent(
    targetPackageName: String,
    targetAppName: String,
    imagePath: String,
    failedAttempts: Int,
  ) {
    intruderEventDao.insert(
      IntruderEventEntity(
        targetPackageName = targetPackageName,
        targetAppName = targetAppName,
        imagePath = imagePath,
        failedAttempts = failedAttempts,
      )
    )
  }

  suspend fun deleteIntruderEvent(event: IntruderEventEntity) {
    withContext(Dispatchers.IO) { runCatching { File(event.imagePath).delete() } }
    intruderEventDao.deleteById(event.id)
  }

  suspend fun clearAllIntruderEvents(events: List<IntruderEventEntity>) {
    withContext(Dispatchers.IO) {
      events.forEach { event -> runCatching { File(event.imagePath).delete() } }
    }
    intruderEventDao.clearAll()
  }
}
