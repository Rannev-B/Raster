package com.example.data

import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import com.example.model.AppUsageStat
import com.example.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LauncherAppsRepository(private val context: Context) {
  private val pm: PackageManager = context.packageManager
  private val iconCache = LruCache<String, ImageBitmap>(160)

  suspend fun loadInstalledApps(usageMap: Map<String, AppUsageStat>): List<InstalledApp> =
    withContext(Dispatchers.IO) {
      val intent =
        Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
      val resolveInfos =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
          @Suppress("DEPRECATION")
          pm.queryIntentActivities(intent, 0)
        }

      val selfPkg = context.packageName
      resolveInfos
        .asSequence()
        .filter { it.activityInfo != null && it.activityInfo.packageName != selfPkg }
        .map { info ->
          val pkg = info.activityInfo.packageName
          val act = info.activityInfo.name
          val label = info.loadLabel(pm).toString().trim().ifEmpty { pkg }
          val isSystem =
            (info.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
          val stat = usageMap[pkg]
          InstalledApp(
            packageName = pkg,
            activityName = act,
            label = label,
            isSystemApp = isSystem,
            launchCount = stat?.launchCount ?: 0,
            lastLaunchedAt = stat?.lastLaunchedAt ?: 0L,
          )
        }
        .distinctBy { it.key }
        .sortedBy { it.label.lowercase() }
        .toList()
    }

  suspend fun loadAppIcon(packageName: String, activityName: String): ImageBitmap? {
    val cacheKey = "$packageName/$activityName"
    iconCache.get(cacheKey)?.let { return it }
    return withContext(Dispatchers.IO) {
      runCatching {
          val component = ComponentName(packageName, activityName)
          val drawable = pm.getActivityIcon(component)
          val bitmap = drawable.toBitmap(width = 128, height = 128).asImageBitmap()
          iconCache.put(cacheKey, bitmap)
          bitmap
        }
        .getOrNull()
    }
  }

  fun launchApp(packageName: String, activityName: String): Boolean {
    return runCatching {
        val intent =
          Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(packageName, activityName)
            flags =
              Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
          }
        context.startActivity(intent)
        true
      }
      .getOrElse {
        runCatching {
            val fallback = pm.getLaunchIntentForPackage(packageName)
            if (fallback != null) {
              fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
              context.startActivity(fallback)
              true
            } else {
              false
            }
          }
          .getOrDefault(false)
      }
  }

  fun openAppInfo(packageName: String) {
    runCatching {
      val intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
          data = Uri.fromParts("package", packageName, null)
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      context.startActivity(intent)
    }
  }

  fun requestUninstall(packageName: String) {
    runCatching {
      val intent =
        Intent(Intent.ACTION_DELETE).apply {
          data = Uri.fromParts("package", packageName, null)
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      context.startActivity(intent)
    }
  }

  fun launchWebSearch(query: String) {
    runCatching {
      val url = "https://www.google.com/search?q=" + Uri.encode(query)
      val intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      context.startActivity(intent)
    }
  }

  fun isDefaultLauncher(): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val roleManager = context.getSystemService(RoleManager::class.java)
      if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
        return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
      }
    }
    val homeIntent =
      Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_HOME) }
    val resolved =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.resolveActivity(homeIntent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
      } else {
        @Suppress("DEPRECATION")
        pm.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
      }
    return resolved?.activityInfo?.packageName == context.packageName
  }

  fun buildDefaultLauncherIntent(): Intent {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val roleManager = context.getSystemService(RoleManager::class.java)
      if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
        return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
      }
    }
    return Intent(Settings.ACTION_HOME_SETTINGS)
  }
}
