package com.example.data

import com.example.data.local.VmDao
import com.example.data.local.VmProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class VmRepository(private val vmDao: VmDao) {

    val vmProfiles: Flow<List<VmProfile>> = vmDao.observeAll().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun seedDefaultsIfEmpty(telemetry: HostHardwareTelemetry) {
        if (vmDao.count() > 0) return

        val maxCores = telemetry.recommendedMaxVmCores
        val halfCores = (maxCores / 2).coerceAtLeast(2)
        val maxRam = telemetry.recommendedMaxVmRamMb
        val now = System.currentTimeMillis()

        val defaults = listOf(
            VmProfile(
                name = "Windows 11 Pro Workstation",
                edition = WindowsEdition.WIN_11_PRO,
                cpuCores = maxCores,
                ramMb = maxRam,
                storageGb = 64,
                gpuDriver = GpuDriverProfile.INDIVIA_RTX_2080,
                cpuGovernor = CpuGovernorMode.TURBO_PINNED,
                framePacing = FramePacingMode.ZERO_LAG_120,
                displayResolution = "1920 x 1080",
                createdAt = now
            ),
            VmProfile(
                name = "Windows 10 Gaming & Apps",
                edition = WindowsEdition.WIN_10_PRO,
                cpuCores = halfCores,
                ramMb = (maxRam * 0.65f).toInt().coerceAtLeast(2048),
                storageGb = 48,
                gpuDriver = GpuDriverProfile.INDIVIA_QUADRO_PRO,
                cpuGovernor = CpuGovernorMode.PERFORMANCE,
                framePacing = FramePacingMode.SMOOTH_90,
                displayResolution = "1920 x 1080",
                createdAt = now + 1
            ),
            VmProfile(
                name = "Windows 7 Ultimate Classic",
                edition = WindowsEdition.WIN_7_ULTIMATE,
                cpuCores = halfCores,
                ramMb = 4096.coerceAtMost(maxRam),
                storageGb = 32,
                gpuDriver = GpuDriverProfile.VULKAN_ZINK_ASYNC,
                cpuGovernor = CpuGovernorMode.PERFORMANCE,
                framePacing = FramePacingMode.SMOOTH_90,
                displayResolution = "1600 x 900",
                createdAt = now + 2
            ),
            VmProfile(
                name = "Windows XP SP3 Retro",
                edition = WindowsEdition.WIN_XP_SP3,
                cpuCores = 2.coerceAtMost(maxCores),
                ramMb = 1024,
                storageGb = 16,
                gpuDriver = GpuDriverProfile.VULKAN_ZINK_ASYNC,
                cpuGovernor = CpuGovernorMode.BALANCED,
                framePacing = FramePacingMode.STANDARD_60,
                displayResolution = "1280 x 720",
                createdAt = now + 3
            )
        )
        vmDao.insertAll(defaults.map { VmProfileEntity.fromDomain(it) })
    }

    suspend fun createVm(profile: VmProfile): Long {
        return vmDao.insert(VmProfileEntity.fromDomain(profile))
    }

    suspend fun updateVm(profile: VmProfile) {
        vmDao.update(VmProfileEntity.fromDomain(profile))
    }

    suspend fun deleteVm(id: Long) {
        vmDao.deleteById(id)
    }

    suspend fun reUpVmToStrongest(profile: VmProfile, telemetry: HostHardwareTelemetry): VmProfile {
        val boosted = profile.copy(
            cpuCores = telemetry.recommendedMaxVmCores,
            ramMb = telemetry.recommendedMaxVmRamMb.coerceAtLeast(profile.edition.minRamMb)
                .coerceAtMost(telemetry.totalRamMb),
            gpuDriver = GpuDriverProfile.strongestFor(profile.edition),
            cpuGovernor = CpuGovernorMode.TURBO_PINNED,
            framePacing = FramePacingMode.ZERO_LAG_120
        )
        vmDao.update(VmProfileEntity.fromDomain(boosted))
        return boosted
    }

    suspend fun reUpAllToStrongest(telemetry: HostHardwareTelemetry) {
        val all = vmDao.getAllOnce().map { it.toDomain() }
        all.forEach { profile ->
            reUpVmToStrongest(profile, telemetry)
        }
    }

    suspend fun recordSessionBoot(profile: VmProfile, addedMinutes: Int = 1) {
        val updated = profile.copy(
            lastBootedAt = System.currentTimeMillis(),
            totalUptimeMinutes = profile.totalUptimeMinutes + addedMinutes
        )
        vmDao.update(VmProfileEntity.fromDomain(updated))
    }

    suspend fun installPackage(profile: VmProfile, packageId: String) {
        val updatedList = (profile.installedPackages + packageId).distinct()
        vmDao.update(VmProfileEntity.fromDomain(profile.copy(installedPackages = updatedList)))
    }

    suspend fun uninstallPackage(profile: VmProfile, packageId: String) {
        val updatedList = profile.installedPackages.filterNot { it == packageId }
        vmDao.update(VmProfileEntity.fromDomain(profile.copy(installedPackages = updatedList)))
    }

    suspend fun saveVmNotes(profile: VmProfile, notes: String) {
        vmDao.update(VmProfileEntity.fromDomain(profile.copy(vmNotesText = notes)))
    }
}
