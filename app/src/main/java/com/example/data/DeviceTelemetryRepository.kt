package com.example.data

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.provider.Settings
import com.example.model.DeviceTelemetry
import com.example.model.NetworkStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class DeviceTelemetryRepository(
  private val context: Context,
  private val appsRepository: LauncherAppsRepository,
) {
  private val cameraManager =
    context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
  private val audioManager =
    context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
  private val activityManager =
    context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
  private val connectivityManager =
    context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

  private val torchCameraId: String? by lazy {
    runCatching {
        cameraManager?.cameraIdList?.firstOrNull { id ->
          val chars = cameraManager.getCameraCharacteristics(id)
          val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
          val lensFacing = chars.get(CameraCharacteristics.LENS_FACING)
          hasFlash && lensFacing == CameraCharacteristics.LENS_FACING_BACK
        }
      }
      .getOrNull()
  }

  @Volatile private var currentTorchState = false

  fun observeTelemetry(): Flow<DeviceTelemetry> = callbackFlow {
    var batteryPercent = 100
    var isCharging = false
    var batteryTempC = 28.0f
    var batteryVoltageMv = 4150
    var torchOn = currentTorchState

    fun readBatteryIntent(intent: Intent?) {
      if (intent == null) return
      val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
      val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
      if (level >= 0 && scale > 0) {
        batteryPercent = ((level * 100f) / scale).toInt().coerceIn(0, 100)
      }
      val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
      isCharging =
        status == BatteryManager.BATTERY_STATUS_CHARGING ||
          status == BatteryManager.BATTERY_STATUS_FULL
      val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 280)
      batteryTempC = tempTenths / 10f
      batteryVoltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4150)
    }

    fun emitSnapshot() {
      val memInfo = ActivityManager.MemoryInfo()
      activityManager?.getMemoryInfo(memInfo)
      val totalRamGb = memInfo.totalMem / (1024f * 1024f * 1024f)
      val availRamGb = memInfo.availMem / (1024f * 1024f * 1024f)
      val usedRamGb = (totalRamGb - availRamGb).coerceAtLeast(0f)

      val stat = StatFs(Environment.getDataDirectory().path)
      val totalStorageGb = (stat.blockCountLong * stat.blockSizeLong) / (1024f * 1024f * 1024f)
      val freeStorageGb = (stat.availableBlocksLong * stat.blockSizeLong) / (1024f * 1024f * 1024f)

      val netStatus = readNetworkStatus()
      val mediaVol = readMediaVolumePercent()
      val ringerMuted =
        audioManager?.ringerMode != AudioManager.RINGER_MODE_NORMAL

      trySend(
        DeviceTelemetry(
          batteryPercent = batteryPercent,
          isCharging = isCharging,
          batteryTempC = batteryTempC,
          batteryVoltageMv = batteryVoltageMv,
          ramUsedGb = usedRamGb,
          ramTotalGb = totalRamGb,
          storageFreeGb = freeStorageGb,
          storageTotalGb = totalStorageGb,
          networkStatus = netStatus,
          isTorchOn = torchOn,
          isTorchAvailable = torchCameraId != null,
          mediaVolumePercent = mediaVol,
          isRingerMuted = ringerMuted,
          isDefaultLauncher = appsRepository.isDefaultLauncher(),
        )
      )
    }

    val initialBattery =
      context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    readBatteryIntent(initialBattery)

    val receiver =
      object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
          when (intent?.action) {
            Intent.ACTION_BATTERY_CHANGED -> readBatteryIntent(intent)
          }
          emitSnapshot()
        }
      }

    val filter =
      IntentFilter().apply {
        addAction(Intent.ACTION_BATTERY_CHANGED)
        addAction(Intent.ACTION_POWER_CONNECTED)
        addAction(Intent.ACTION_POWER_DISCONNECTED)
        addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
        addAction("android.media.VOLUME_CHANGED_ACTION")
      }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
    } else {
      @Suppress("UnspecifiedRegisterReceiverFlag")
      context.registerReceiver(receiver, filter)
    }

    val torchCallback =
      object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
          if (cameraId == torchCameraId) {
            torchOn = enabled
            currentTorchState = enabled
            emitSnapshot()
          }
        }
      }
    runCatching {
      cameraManager?.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
    }

    emitSnapshot()

    val poller =
      launch {
        while (isActive) {
          delay(2500L)
          emitSnapshot()
        }
      }

    awaitClose {
      poller.cancel()
      runCatching { context.unregisterReceiver(receiver) }
      runCatching { cameraManager?.unregisterTorchCallback(torchCallback) }
    }
  }

  private fun readNetworkStatus(): NetworkStatus {
    val cm = connectivityManager ?: return NetworkStatus.OFFLINE
    val network = cm.activeNetwork ?: return NetworkStatus.OFFLINE
    val caps = cm.getNetworkCapabilities(network) ?: return NetworkStatus.OFFLINE
    return when {
      caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkStatus.WIFI
      caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkStatus.CELLULAR
      caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkStatus.ETHERNET
      else -> NetworkStatus.OFFLINE
    }
  }

  private fun readMediaVolumePercent(): Int {
    val am = audioManager ?: return 0
    val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
    val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    return ((current * 100f) / max).toInt().coerceIn(0, 100)
  }

  fun toggleTorch(): Boolean {
    val camId = torchCameraId ?: return false
    return runCatching {
        val next = !currentTorchState
        cameraManager?.setTorchMode(camId, next)
        currentTorchState = next
        true
      }
      .getOrDefault(false)
  }

  fun stepMediaVolume(delta: Int) {
    val am = audioManager ?: return
    val direction = if (delta >= 0) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER
    am.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, 0)
  }

  fun setMediaVolumePercent(percent: Int) {
    val am = audioManager ?: return
    val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
    val target = ((percent.coerceIn(0, 100) / 100f) * max).toInt()
    am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
  }

  fun openConnectivityPanel() {
    runCatching {
      val action =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          Settings.Panel.ACTION_INTERNET_CONNECTIVITY
        } else {
          Settings.ACTION_WIFI_SETTINGS
        }
      context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
  }

  fun openBluetoothSettings() {
    runCatching {
      context.startActivity(
        Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      )
    }
  }

  fun openSoundSettings() {
    runCatching {
      val action =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          Settings.Panel.ACTION_VOLUME
        } else {
          Settings.ACTION_SOUND_SETTINGS
        }
      context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
  }
}
