package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import java.io.File

data class HostHardwareTelemetry(
    val deviceModel: String,
    val manufacturer: String,
    val hardwareBoard: String,
    val socInfo: String,
    val primaryAbi: String,
    val supportedAbis: List<String>,
    val cpuCoreCount: Int,
    val maxCpuFreqMhz: Int,
    val currentCpuFreqMhz: Int,
    val perCoreCurrentMhz: List<Int>,
    val totalRamMb: Int,
    val availableRamMb: Int,
    val totalStorageGb: Int,
    val availableStorageGb: Int,
    val vulkanSupported: Boolean,
    val vulkanLevel: Int,
    val glEsVersion: String,
    val batteryTempCelsius: Float,
    val batteryLevelPercent: Int,
    val androidVersion: String,
    val hostReadinessScore: Int
) {
    val recommendedMaxVmCores: Int
        get() = cpuCoreCount.coerceAtLeast(2)

    val recommendedMaxVmRamMb: Int
        get() = ((totalRamMb * 0.72f).toInt() / 512 * 512).coerceIn(2048, 16384)
}

object DeviceTelemetryProvider {

    fun collect(context: Context): HostHardwareTelemetry {
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val perCoreMax = (0 until cores).mapNotNull { idx ->
            readSysInt("/sys/devices/system/cpu/cpu$idx/cpufreq/cpuinfo_max_freq")?.let { it / 1000 }
        }
        val perCoreCur = (0 until cores).map { idx ->
            readSysInt("/sys/devices/system/cpu/cpu$idx/cpufreq/scaling_cur_freq")?.let { it / 1000 }
                ?: perCoreMax.getOrElse(idx) { 1800 }
        }
        val maxMhz = perCoreMax.maxOrNull() ?: 2400
        val curMhz = perCoreCur.maxOrNull() ?: maxMhz

        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)
        val totalRamMb = if (memInfo.totalMem > 0L) (memInfo.totalMem / (1024L * 1024L)).toInt() else 4096
        val availRamMb = if (memInfo.availMem > 0L) (memInfo.availMem / (1024L * 1024L)).toInt() else 2048

        val statFs = StatFs(Environment.getDataDirectory().path)
        val totalStorageGb = ((statFs.blockCountLong * statFs.blockSizeLong) / (1024L * 1024L * 1024L)).toInt()
        val availStorageGb = ((statFs.availableBlocksLong * statFs.blockSizeLong) / (1024L * 1024L * 1024L)).toInt()

        val pm = context.packageManager
        val vulkanSupported = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL)
        } else {
            false
        }
        val vulkanVersion = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            pm.systemAvailableFeatures
                .firstOrNull { it.name == PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL }
                ?.version ?: 0
        } else {
            0
        }

        val glEsVersion = activityManager?.deviceConfigurationInfo?.glEsVersion ?: "3.0"

        val batteryStatus = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val tempTenths = batteryStatus?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 300) ?: 300
        val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, 80) ?: 80
        val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, 100)?.coerceAtLeast(1) ?: 100
        val batteryPct = (level * 100) / scale

        val abis = Build.SUPPORTED_ABIS?.toList().orEmpty().ifEmpty { listOf("arm64-v8a") }
        val is64Bit = abis.any { it.contains("64") }

        val socLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            "${Build.SOC_MANUFACTURER} ${Build.SOC_MODEL}".trim().ifBlank { Build.HARDWARE }
        } else {
            Build.HARDWARE
        }

        val coreScore = ((cores.coerceAtMost(8) / 8f) * 30f).toInt()
        val ramScore = ((totalRamMb.coerceAtMost(12288) / 12288f) * 30f).toInt()
        val gpuScore = if (vulkanSupported) 25 else 15
        val abiScore = if (is64Bit) 15 else 6
        val readiness = (coreScore + ramScore + gpuScore + abiScore).coerceIn(35, 100)

        return HostHardwareTelemetry(
            deviceModel = Build.MODEL ?: "Android Device",
            manufacturer = Build.MANUFACTURER?.replaceFirstChar { it.uppercase() } ?: "Android",
            hardwareBoard = Build.BOARD ?: Build.HARDWARE ?: "Unknown",
            socInfo = socLabel,
            primaryAbi = abis.first(),
            supportedAbis = abis,
            cpuCoreCount = cores,
            maxCpuFreqMhz = maxMhz,
            currentCpuFreqMhz = curMhz,
            perCoreCurrentMhz = perCoreCur,
            totalRamMb = totalRamMb,
            availableRamMb = availRamMb,
            totalStorageGb = totalStorageGb.coerceAtLeast(16),
            availableStorageGb = availStorageGb.coerceAtLeast(4),
            vulkanSupported = vulkanSupported,
            vulkanLevel = vulkanVersion,
            glEsVersion = glEsVersion,
            batteryTempCelsius = tempTenths / 10f,
            batteryLevelPercent = batteryPct,
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            hostReadinessScore = readiness
        )
    }

    private fun readSysInt(path: String): Int? {
        return try {
            val file = File(path)
            if (file.exists() && file.canRead()) {
                file.readText().trim().toIntOrNull()
            } else {
                null
            }
        } catch (_: Throwable) {
            null
        }
    }
}
