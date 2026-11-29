package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.CpuGovernorMode
import com.example.data.FramePacingMode
import com.example.data.GpuDriverProfile
import com.example.data.VmProfile
import com.example.data.WindowsEdition

@Entity(tableName = "vm_profiles")
data class VmProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val editionKey: String,
    val cpuCores: Int,
    val ramMb: Int,
    val storageGb: Int,
    val gpuDriverKey: String,
    val cpuGovernorKey: String,
    val framePacingKey: String,
    val displayResolution: String,
    val isoUri: String?,
    val isoFileName: String?,
    val isoSizeLabel: String?,
    val lastBootedAt: Long?,
    val totalUptimeMinutes: Int,
    val createdAt: Long,
    val installedPackagesCsv: String = "",
    val vmNotesText: String = ""
) {
    fun toDomain(): VmProfile = VmProfile(
        id = id,
        name = name,
        edition = WindowsEdition.fromKey(editionKey),
        cpuCores = cpuCores,
        ramMb = ramMb,
        storageGb = storageGb,
        gpuDriver = GpuDriverProfile.fromKey(gpuDriverKey),
        cpuGovernor = CpuGovernorMode.fromKey(cpuGovernorKey),
        framePacing = FramePacingMode.fromKey(framePacingKey),
        displayResolution = displayResolution,
        isoUri = isoUri,
        isoFileName = isoFileName,
        isoSizeLabel = isoSizeLabel,
        lastBootedAt = lastBootedAt,
        totalUptimeMinutes = totalUptimeMinutes,
        createdAt = createdAt,
        installedPackages = installedPackagesCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() },
        vmNotesText = vmNotesText
    )

    companion object {
        fun fromDomain(profile: VmProfile): VmProfileEntity = VmProfileEntity(
            id = profile.id,
            name = profile.name,
            editionKey = profile.edition.key,
            cpuCores = profile.cpuCores,
            ramMb = profile.ramMb,
            storageGb = profile.storageGb,
            gpuDriverKey = profile.gpuDriver.key,
            cpuGovernorKey = profile.cpuGovernor.key,
            framePacingKey = profile.framePacing.key,
            displayResolution = profile.displayResolution,
            isoUri = profile.isoUri,
            isoFileName = profile.isoFileName,
            isoSizeLabel = profile.isoSizeLabel,
            lastBootedAt = profile.lastBootedAt,
            totalUptimeMinutes = profile.totalUptimeMinutes,
            createdAt = profile.createdAt,
            installedPackagesCsv = profile.installedPackages.distinct().joinToString(","),
            vmNotesText = profile.vmNotesText
        )
    }
}
