package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppUsageStat
import com.example.model.HabitCounter
import com.example.model.LauncherConfig
import com.example.model.MemoTask
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.rasterDataStore by preferencesDataStore(name = "raster_launcher_prefs")

class LauncherConfigRepository(private val context: Context) {
  private val moshi: Moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

  private val configAdapter = moshi.adapter(LauncherConfig::class.java)
  private val memoListAdapter =
    moshi.adapter<List<MemoTask>>(
      Types.newParameterizedType(List::class.java, MemoTask::class.java)
    )
  private val habitListAdapter =
    moshi.adapter<List<HabitCounter>>(
      Types.newParameterizedType(List::class.java, HabitCounter::class.java)
    )
  private val usageMapAdapter =
    moshi.adapter<Map<String, AppUsageStat>>(
      Types.newParameterizedType(Map::class.java, String::class.java, AppUsageStat::class.java)
    )

  private object Keys {
    val CONFIG = stringPreferencesKey("launcher_config_json")
    val MEMOS = stringPreferencesKey("memo_tasks_json")
    val HABITS = stringPreferencesKey("habit_counters_json")
    val USAGE = stringPreferencesKey("app_usage_json")
  }

  val configFlow: Flow<LauncherConfig> =
    context.rasterDataStore.data.map { prefs ->
      val raw = prefs[Keys.CONFIG]
      if (raw.isNullOrBlank()) {
        LauncherConfig()
      } else {
        runCatching { configAdapter.fromJson(raw) }.getOrNull() ?: LauncherConfig()
      }
    }

  val memosFlow: Flow<List<MemoTask>> =
    context.rasterDataStore.data.map { prefs ->
      val raw = prefs[Keys.MEMOS]
      if (raw.isNullOrBlank()) {
        defaultMemos()
      } else {
        runCatching { memoListAdapter.fromJson(raw) }.getOrNull() ?: defaultMemos()
      }
    }

  val habitsFlow: Flow<List<HabitCounter>> =
    context.rasterDataStore.data.map { prefs ->
      val raw = prefs[Keys.HABITS]
      if (raw.isNullOrBlank()) {
        defaultHabits()
      } else {
        runCatching { habitListAdapter.fromJson(raw) }.getOrNull() ?: defaultHabits()
      }
    }

  val usageFlow: Flow<Map<String, AppUsageStat>> =
    context.rasterDataStore.data.map { prefs ->
      val raw = prefs[Keys.USAGE]
      if (raw.isNullOrBlank()) {
        emptyMap()
      } else {
        runCatching { usageMapAdapter.fromJson(raw) }.getOrNull() ?: emptyMap()
      }
    }

  suspend fun saveConfig(config: LauncherConfig) {
    context.rasterDataStore.edit { prefs -> prefs[Keys.CONFIG] = configAdapter.toJson(config) }
  }

  suspend fun saveMemos(memos: List<MemoTask>) {
    context.rasterDataStore.edit { prefs -> prefs[Keys.MEMOS] = memoListAdapter.toJson(memos) }
  }

  suspend fun saveHabits(habits: List<HabitCounter>) {
    context.rasterDataStore.edit { prefs -> prefs[Keys.HABITS] = habitListAdapter.toJson(habits) }
  }

  suspend fun recordAppLaunch(packageName: String) {
    context.rasterDataStore.edit { prefs ->
      val current =
        prefs[Keys.USAGE]?.let { runCatching { usageMapAdapter.fromJson(it) }.getOrNull() }
          ?: emptyMap()
      val prev = current[packageName] ?: AppUsageStat()
      val updated =
        current.toMutableMap().apply {
          this[packageName] =
            AppUsageStat(
              launchCount = prev.launchCount + 1,
              lastLaunchedAt = System.currentTimeMillis(),
            )
        }
      prefs[Keys.USAGE] = usageMapAdapter.toJson(updated)
    }
  }

  private fun defaultMemos(): List<MemoTask> =
    listOf(
      MemoTask(id = "m1", text = "Review Swiss grid alignment", isDone = false),
      MemoTask(id = "m2", text = "Hold any widget to resize span", isDone = false),
      MemoTask(id = "m3", text = "Customize theme in SYS Studio", isDone = true),
    )

  private fun defaultHabits(): List<HabitCounter> =
    listOf(
      HabitCounter(id = "h1", label = "DEEP WORK", count = 2, target = 4, unit = "BLK"),
      HabitCounter(id = "h2", label = "HYDRATION", count = 5, target = 8, unit = "CUP"),
      HabitCounter(id = "h3", label = "MOVEMENT", count = 1, target = 2, unit = "SES"),
    )
}
