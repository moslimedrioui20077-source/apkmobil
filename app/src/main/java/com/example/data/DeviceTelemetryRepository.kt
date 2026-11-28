package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.roundToInt

enum class ChargeSource {
    NONE,
    AC,
    USB,
    WIRELESS,
    FULL
}

data class BatterySnapshot(
    val levelPercent: Int = 0,
    val isCharging: Boolean = false,
    val chargeSource: ChargeSource = ChargeSource.NONE,
    val temperatureC: Float = 0f,
    val voltageV: Float = 0f,
    val isHealthy: Boolean = true
)

data class StorageSnapshot(
    val totalBytes: Long = 0L,
    val availableBytes: Long = 0L
) {
    val usedBytes: Long get() = (totalBytes - availableBytes).coerceAtLeast(0L)
    val usedFraction: Float
        get() = if (totalBytes > 0L) (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}

enum class NetworkState {
    WIFI,
    CELLULAR,
    OTHER,
    OFFLINE
}

data class DeviceHardwareSpecs(
    val brandModel: String,
    val androidVersion: String,
    val sdkInt: Int,
    val screenResolution: String,
    val densityDpi: Int,
    val cpuAbi: String,
    val hasFlashlight: Boolean
)

enum class HapticPattern {
    TAP,
    DOUBLE_PULSE,
    ALERT
}

class DeviceTelemetryRepository(private val context: Context) {

    fun observeBattery(): Flow<BatterySnapshot> = callbackFlow {
        fun parseIntent(intent: Intent?): BatterySnapshot {
            if (intent == null) return BatterySnapshot()
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            val percent = if (level >= 0) ((level * 100f) / scale).roundToInt().coerceIn(0, 100) else 0
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
            val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
            val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)
            val health = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)

            val isFull = status == BatteryManager.BATTERY_STATUS_FULL
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || isFull
            val source = when {
                isFull -> ChargeSource.FULL
                plugged == BatteryManager.BATTERY_PLUGGED_AC -> ChargeSource.AC
                plugged == BatteryManager.BATTERY_PLUGGED_USB -> ChargeSource.USB
                plugged == BatteryManager.BATTERY_PLUGGED_WIRELESS -> ChargeSource.WIRELESS
                else -> ChargeSource.NONE
            }
            return BatterySnapshot(
                levelPercent = percent,
                isCharging = isCharging,
                chargeSource = source,
                temperatureC = tempTenths / 10f,
                voltageV = voltageMv / 1000f,
                isHealthy = health == BatteryManager.BATTERY_HEALTH_GOOD
            )
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(parseIntent(intent))
            }
        }

        val initialIntent = context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        trySend(parseIntent(initialIntent))

        awaitClose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: IllegalArgumentException) {
            }
        }
    }

    fun readStorage(): StorageSnapshot {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            StorageSnapshot(
                totalBytes = stat.totalBytes,
                availableBytes = stat.availableBytes
            )
        } catch (_: Exception) {
            StorageSnapshot()
        }
    }

    fun observeNetwork(): Flow<NetworkState> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        fun currentState(): NetworkState {
            val network = cm.activeNetwork ?: return NetworkState.OFFLINE
            val caps = cm.getNetworkCapabilities(network) ?: return NetworkState.OFFLINE
            val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            if (!hasInternet) return NetworkState.OFFLINE
            return when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkState.WIFI
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkState.CELLULAR
                else -> NetworkState.OTHER
            }
        }

        trySend(currentState())

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(currentState())
            }

            override fun onLost(network: Network) {
                trySend(currentState())
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                trySend(currentState())
            }
        }

        try {
            cm.registerDefaultNetworkCallback(callback)
        } catch (_: Exception) {
            trySend(currentState())
        }

        awaitClose {
            try {
                cm.unregisterNetworkCallback(callback)
            } catch (_: Exception) {
            }
        }
    }

    fun readDeviceSpecs(): DeviceHardwareSpecs {
        val manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
        val model = Build.MODEL
        val displayModel = if (model.startsWith(manufacturer, ignoreCase = true)) {
            model
        } else {
            "$manufacturer $model"
        }
        val metrics = context.resources.displayMetrics
        val resolution = "${metrics.widthPixels} × ${metrics.heightPixels}"
        val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "ARM"
        val hasFlash = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)

        return DeviceHardwareSpecs(
            brandModel = displayModel,
            androidVersion = "Android ${Build.VERSION.RELEASE}",
            sdkInt = Build.VERSION.SDK_INT,
            screenResolution = resolution,
            densityDpi = metrics.densityDpi,
            cpuAbi = abi,
            hasFlashlight = hasFlash
        )
    }

    fun setTorchEnabled(enabled: Boolean): Boolean {
        return try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return false
            cameraManager.setTorchMode(cameraId, enabled)
            true
        } catch (_: Exception) {
            false
        }
    }

    @Suppress("DEPRECATION")
    fun triggerHaptic(pattern: HapticPattern) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (!vibrator.hasVibrator()) return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = when (pattern) {
                    HapticPattern.TAP -> VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE)
                    HapticPattern.DOUBLE_PULSE -> VibrationEffect.createWaveform(longArrayOf(0, 45, 70, 55), -1)
                    HapticPattern.ALERT -> VibrationEffect.createWaveform(longArrayOf(0, 120, 80, 180), -1)
                }
                vibrator.vibrate(effect)
            } else {
                when (pattern) {
                    HapticPattern.TAP -> vibrator.vibrate(25)
                    HapticPattern.DOUBLE_PULSE -> vibrator.vibrate(longArrayOf(0, 45, 70, 55), -1)
                    HapticPattern.ALERT -> vibrator.vibrate(longArrayOf(0, 120, 80, 180), -1)
                }
            }
        } catch (_: Exception) {
        }
    }
}
