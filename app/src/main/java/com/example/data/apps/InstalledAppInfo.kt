package com.example.data.apps

import android.graphics.drawable.Drawable

data class InstalledAppInfo(
  val packageName: String,
  val appName: String,
  val isSystemApp: Boolean,
  val isLocked: Boolean,
  val icon: Drawable? = null,
)
