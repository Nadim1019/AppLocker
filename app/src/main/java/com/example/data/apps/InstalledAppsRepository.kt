package com.example.data.apps

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InstalledAppsRepository(private val context: Context) {
  private val packageManager: PackageManager = context.packageManager
  private val iconCache = LruCache<String, Drawable>(120)

  suspend fun loadLaunchableApps(): List<RawAppEntry> =
    withContext(Dispatchers.IO) {
      val mainIntent =
        Intent(Intent.ACTION_MAIN, null).apply { addCategory(Intent.CATEGORY_LAUNCHER) }

      val resolveInfos =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          packageManager.queryIntentActivities(
            mainIntent,
            PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong()),
          )
        } else {
          @Suppress("DEPRECATION")
          packageManager.queryIntentActivities(mainIntent, 0)
        }

      val seenPackages = HashSet<String>()
      val apps = ArrayList<RawAppEntry>(resolveInfos.size)

      for (info in resolveInfos) {
        val pkg = info.activityInfo?.packageName ?: continue
        if (pkg == context.packageName || !seenPackages.add(pkg)) continue

        val appInfo = info.activityInfo.applicationInfo
        val label =
          info.loadLabel(packageManager)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
        val isSystem =
          (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
            (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0

        if (iconCache.get(pkg) == null) {
          runCatching { info.loadIcon(packageManager) }
            .getOrNull()
            ?.let { iconCache.put(pkg, it) }
        }

        apps.add(
          RawAppEntry(
            packageName = pkg,
            appName = label,
            isSystemApp = isSystem,
          )
        )
      }

      apps.sortedBy { it.appName.lowercase() }
    }

  fun getAppIcon(packageName: String): Drawable? {
    iconCache.get(packageName)?.let { return it }
    val loaded = runCatching { packageManager.getApplicationIcon(packageName) }.getOrNull()
    if (loaded != null) {
      iconCache.put(packageName, loaded)
    }
    return loaded
  }

  fun getAppName(packageName: String): String {
    return runCatching {
        val info =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getApplicationInfo(
              packageName,
              PackageManager.ApplicationInfoFlags.of(0),
            )
          } else {
            @Suppress("DEPRECATION")
            packageManager.getApplicationInfo(packageName, 0)
          }
        packageManager.getApplicationLabel(info).toString()
      }
      .getOrDefault(packageName)
  }

  data class RawAppEntry(
    val packageName: String,
    val appName: String,
    val isSystemApp: Boolean,
  )
}
